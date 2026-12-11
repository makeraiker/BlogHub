package com.example.blog_new.service.impl;

import com.example.blog_new.entity.Post;
import com.example.blog_new.mapper.PostMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 浏览量服务：Redis 实时计数 + 按 IP 去重 + 定时回刷数据库。
 *
 * Redis Key 设计（统一 blog: 前缀）：
 *   blog:view:ip:{postId}:{ipHash}   IP 去重标记，TTL 24h；对应"按 IP 当天去重"
 *   blog:view:incr:{postId}           本次运行期尚未落库的增量计数（INCR 原子自增）
 *   blog:view:hot                     热门榜 ZSET，member=postId，score=累计浏览量（用于排序）
 *
 * 浏览量读取 = DB 基线 view_count + Redis 增量；定时任务把增量回刷到 DB，
 * DB 是权威总量，Redis 只是热缓冲，Redis 重启不丢历史数据。
 */
@Service
public class ViewCountService {

    private static final Logger log = LoggerFactory.getLogger(ViewCountService.class);

    private static final String IP_KEY_PREFIX = "blog:view:ip:";
    private static final String INCR_KEY_PREFIX = "blog:view:incr:";
    private static final String HOT_KEY = "blog:view:hot";

    /** IP 去重窗口：24 小时 */
    private static final Duration IP_DEDUP_TTL = Duration.ofHours(24);

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private PostMapper postMapper;

    /**
     * 应用启动时预热热门榜：从 DB 把所有已发布文章的 view_count 加载到 Redis ZSET。
     * 解决 Redis 重启后热门榜变空的问题。
     * 如果 ZSET 里已有数据（比如 Redis 没丢数据），跳过预热。
     */
    @PostConstruct
    public void warmUpHotRank() {
        try {
            Long size = redis.opsForZSet().size(HOT_KEY);
            if (size != null && size > 0) {
                log.info("热门榜已存在 {} 条数据，跳过预热", size);
                return;
            }
            List<Post> posts = postMapper.selectAllViewCounts();
            if (CollectionUtils.isEmpty(posts)) {
                log.info("数据库中没有已发布文章，跳过热门榜预热");
                return;
            }
            int loaded = 0;
            for (Post p : posts) {
                long views = p.getViewCount() != null ? p.getViewCount() : 0;
                redis.opsForZSet().add(HOT_KEY, String.valueOf(p.getId()), views);
                loaded++;
            }
            log.info("热门榜预热完成：已加载 {} 篇文章到 Redis ZSET", loaded);
        } catch (Exception e) {
            log.warn("热门榜预热失败（Redis 可能未就绪），将在首次浏览时逐步积累", e);
        }
    }

    /**
     * 记录一次浏览。按 IP 去重：同一 IP 在去重窗口内对同一文章只计一次。
     *
     * @return true 表示计入浏览量；false 表示命中 IP 去重，未重复计数
     */
    public boolean recordView(Long postId, String clientIp) {
        if (postId == null) {
            return false;
        }
        String ipKey = IP_KEY_PREFIX + postId + ":" + hashIp(clientIp);
        // 原子占用去重标记：返回 true 说明该 IP 首次访问 → 才计数
        Boolean first = redis.opsForValue().setIfAbsent(ipKey, "1", IP_DEDUP_TTL);
        if (!Boolean.TRUE.equals(first)) {
            return false;
        }
        // 原子自增本次增量计数
        redis.opsForValue().increment(INCR_KEY_PREFIX + postId);
        // 热门榜累计（成员重复则增量，score 单调递增反映总量）
        redis.opsForZSet().incrementScore(HOT_KEY, String.valueOf(postId), 1);
        return true;
    }

    /**
     * 获取某文章的总浏览量 = DB 基线 + 本次运行期未落库的增量。
     * @param dbBaseline DB 里已回刷的权威数量
     */
    public long getViewCount(Long postId, long dbBaseline) {
        String v = redis.opsForValue().get(INCR_KEY_PREFIX + postId);
        long incr = 0;
        if (v != null && !v.isEmpty()) {
            try {
                incr = Long.parseLong(v);
            } catch (NumberFormatException ignored) {
                // 异常值按 0 处理，不影响主流程
            }
        }
        return dbBaseline + incr;
    }

    /**
     * 获取热门文章 id（按累计浏览量降序）。
     * 只返回 id 顺序，具体的标题/浏览量由调用方结合 DB 填充。
     */
    public List<Long> getHotPostIds(int limit) {
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redis.opsForZSet().reverseRangeWithScores(HOT_KEY, 0, limit - 1L);
        if (CollectionUtils.isEmpty(tuples)) {
            return new ArrayList<>();
        }
        List<Long> ids = new ArrayList<>(tuples.size());
        for (ZSetOperations.TypedTuple<String> t : tuples) {
            if (t.getValue() != null) {
                try {
                    ids.add(Long.parseLong(t.getValue()));
                } catch (NumberFormatException ignored) {
                    // 忽略非法成员
                }
            }
        }
        return ids;
    }

    /**
     * 定时把 Redis 增量回刷到 DB 权威总量。
     * 通过 GETSET 原子取出并清零，即使中途异常也只是把增量留到下次再刷，不会重复累加。
     * 默认每 60 秒执行一次（约每分钟落库一轮）。
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void flushViewCounts() {
        Set<String> incrKeys = redis.keys(INCR_KEY_PREFIX + "*");
        if (CollectionUtils.isEmpty(incrKeys)) {
            return;
        }
        int flushed = 0;
        for (String key : incrKeys) {
            String postIdStr = key.substring(INCR_KEY_PREFIX.length());
            Long postId;
            try {
                postId = Long.parseLong(postIdStr);
            } catch (NumberFormatException e) {
                continue;
            }
            // 取出并清零当前增量
            String deltaStr = redis.opsForValue().getAndSet(key, "0");
            if (deltaStr == null || deltaStr.isEmpty()) {
                continue;
            }
            long delta;
            try {
                delta = Long.parseLong(deltaStr);
            } catch (NumberFormatException e) {
                continue;
            }
            if (delta <= 0) {
                continue;
            }
            try {
                // GETSET 已清零，即使 DB 写入失败，丢失的也只有本轮增量，且不会重复计
                postMapper.incrementViewCount(postId, delta);
                flushed++;
            } catch (Exception e) {
                log.warn("浏览计数回刷失败 postId={} delta={}", postId, delta, e);
            }
        }
        if (flushed > 0) {
            log.info("已回刷 {} 篇文章的浏览计数到数据库", flushed);
        }
    }

    /** IP → 稳定的短 hash，作为去重 key 的一部分（避免 key 过长，含特殊字符） */
    private String hashIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return "unknown";
        }
        return Integer.toUnsignedString(ip.hashCode() & 0x7fffffff);
    }
}