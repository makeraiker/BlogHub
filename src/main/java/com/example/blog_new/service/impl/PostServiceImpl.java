package com.example.blog_new.service.impl;

import com.example.blog_new.entity.Post;
import com.example.blog_new.entity.User;
import com.example.blog_new.entity.dto.PostDetailDto;
import com.example.blog_new.entity.dto.PostEditDto;
import com.example.blog_new.entity.dto.PostListItemDto;
import com.example.blog_new.entity.dto.PostRequest;
import com.example.blog_new.mapper.PostMapper;
import com.example.blog_new.mapper.UserMapper;
import com.example.blog_new.service.IMinioService;
import com.example.blog_new.service.IPostService;
import com.example.blog_new.vo.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PostServiceImpl implements IPostService {

    private static final Pattern IMAGE_URL_PATTERN = Pattern.compile("/api/post/image/([^\\s\"'()]+)");

    @Autowired
    private PostMapper postMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private IMinioService minioService;
    @Autowired
    private ViewCountService viewCountService;

    @Override
    public ResponseMessage<Long> createPost(String username, PostRequest req) {
        if (req.getTitle() == null || req.getTitle().trim().isEmpty()) {
            return ResponseMessage.fail(501, "标题不能为空", null);
        }
        if (req.getContent() == null || req.getContent().trim().isEmpty()) {
            return ResponseMessage.fail(501, "内容不能为空", null);
        }

        User user = userMapper.findUserByUserName(username);
        if (user == null) {
            return ResponseMessage.fail(502, "用户不存在", null);
        }

        Post post = new Post();
        post.setAuthorId(user.getId());
        post.setTitle(req.getTitle().trim());
        post.setContent(req.getContent());
        post.setExcerpt(req.getExcerpt());
        post.setCover(req.getCover());
        post.setCategory(req.getCategory());
        post.setStatus("published".equals(req.getStatus()) ? 1 : 0);
        post.setTags(joinTags(req.getTags()));

        postMapper.insert(post);
        return ResponseMessage.success(post.getId());
    }

    @Override
    public ResponseMessage<Void> updatePost(String username, Long id, PostRequest req) {
        Post post = postMapper.findById(id);
        if (post == null) {
            return ResponseMessage.fail(504, "文章不存在", null);
        }

        // 校验作者：仅作者本人可编辑
        User user = userMapper.findUserByUserName(username);
        if (user == null || user.getId() != post.getAuthorId()) {
            return ResponseMessage.fail(403, "无权限编辑该文章", null);
        }

        post.setTitle(req.getTitle().trim());
        post.setContent(req.getContent());
        post.setExcerpt(req.getExcerpt());
        post.setCover(req.getCover());
        post.setCategory(req.getCategory());
        post.setStatus("published".equals(req.getStatus()) ? 1 : 0);
        post.setTags(joinTags(req.getTags()));

        int rows = postMapper.update(post);
        if (rows == 0) {
            return ResponseMessage.fail(500, "更新失败", null);
        }
        return ResponseMessage.success();
    }

    @Override
    public ResponseMessage<PostEditDto> getPostForEdit(Long id) {
        Post post = postMapper.findById(id);
        if (post == null) {
            return ResponseMessage.fail(504, "文章不存在", null);
        }

        PostEditDto dto = new PostEditDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setExcerpt(post.getExcerpt());
        dto.setCategory(post.getCategory());

        // tags 逗号分隔字符串 → 数组
        dto.setTags(splitTags(post.getTags()));

        // 封面：库存的是后端代理 URL（/api/post/image/...），前端可直接展示，原样返回
        dto.setCover(post.getCover() != null ? post.getCover() : "");

        // status 0/1 → draft/published
        dto.setStatus(post.getStatus() != null && post.getStatus() == 1 ? "published" : "draft");

        return ResponseMessage.success(dto);
    }

    @Override
    public ResponseMessage<List<PostListItemDto>> getPostList() {
        List<Post> posts = postMapper.selectAll();
        List<PostListItemDto> result = new ArrayList<>();
        for (Post p : posts) {
            PostListItemDto dto = new PostListItemDto();
            dto.setId(p.getId());
            dto.setTitle(p.getTitle());
            dto.setExcerpt(p.getExcerpt() != null ? p.getExcerpt() : "");
            dto.setCover(resolveImageUrls(p.getCover()));
            dto.setCategory(p.getCategory() != null ? p.getCategory() : "");
            dto.setTags(splitTags(p.getTags()));
            dto.setAuthor(p.getAuthorName() != null ? p.getAuthorName() : "Unknown");
            dto.setDate(p.getCreateTime() != null ? p.getCreateTime().toLocalDate().toString() : "");
            // views：DB 基线 + Redis 未落库增量；comments 暂无来源，默认 0
            dto.setViews(Math.toIntExact(viewCountService.getViewCount(p.getId(), p.getViewCount() != null ? p.getViewCount() : 0)));
            dto.setComments(0);
            result.add(dto);
        }
        return ResponseMessage.success(result);
    }

    @Override
    public ResponseMessage<PostDetailDto> getPostDetail(Long id, String clientIp) {
        Post post = postMapper.findDetailById(id);
        if (post == null) {
            return ResponseMessage.fail(504, "文章不存在", null);
        }

        // 记录一次浏览（按 IP 去重）
        viewCountService.recordView(id, clientIp);

        PostDetailDto dto = new PostDetailDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        // 详情页为只读展示，把文中的代理图片地址动态替换为 MinIO 预签名地址供 <img> 直接加载
        dto.setContent(resolveImageUrls(post.getContent()));
        dto.setExcerpt(post.getExcerpt() != null ? post.getExcerpt() : "");
        dto.setCover(resolveImageUrls(post.getCover()));
        dto.setCategory(post.getCategory() != null ? post.getCategory() : "");
        dto.setTags(splitTags(post.getTags()));
        dto.setAuthor(post.getAuthorName() != null ? post.getAuthorName() : "Unknown");
        dto.setDate(post.getCreateTime() != null ? post.getCreateTime().toLocalDate().toString() : "");
        dto.setViews(Math.toIntExact(viewCountService.getViewCount(id, post.getViewCount() != null ? post.getViewCount() : 0)));
        return ResponseMessage.success(dto);
    }

    @Override
    public ResponseMessage<List<PostListItemDto>> getHotPosts(int limit) {
        List<Long> hotIds = viewCountService.getHotPostIds(limit);
        if (hotIds.isEmpty()) {
            return ResponseMessage.success(Collections.emptyList());
        }
        List<PostListItemDto> result = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (Long id : hotIds) {
            // 热门榜可能包含已删除/已下线的文章，做一次过滤
            if (!seen.add(id)) {
                continue;
            }
            Post p = postMapper.findDetailById(id);
            if (p == null) {
                continue;
            }
            PostListItemDto dto = new PostListItemDto();
            dto.setId(p.getId());
            dto.setTitle(p.getTitle());
            dto.setExcerpt(p.getExcerpt() != null ? p.getExcerpt() : "");
            dto.setCover(resolveImageUrls(p.getCover()));
            dto.setCategory(p.getCategory() != null ? p.getCategory() : "");
            dto.setTags(splitTags(p.getTags()));
            dto.setAuthor(p.getAuthorName() != null ? p.getAuthorName() : "Unknown");
            dto.setDate(p.getCreateTime() != null ? p.getCreateTime().toLocalDate().toString() : "");
            dto.setViews(Math.toIntExact(viewCountService.getViewCount(id, p.getViewCount() != null ? p.getViewCount() : 0)));
            dto.setComments(0);
            result.add(dto);
        }
        return ResponseMessage.success(result);
    }

    /**
     * 把文本中的后端图片代理地址 /api/post/image/{objectKey}
     * 动态替换为 MinIO 实时预签名地址。仅在只读展示时使用，绝不写回数据库。
     */
    private String resolveImageUrls(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher m = IMAGE_URL_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String objectKey = m.group(1);
            m.appendReplacement(sb, Matcher.quoteReplacement(minioService.getPresignedUrl(objectKey)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // tags 逗号分隔字符串 → 数组（去除空白项）
    private List<String> splitTags(String tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> list = new ArrayList<>();
        for (String t : tags.split(",")) {
            if (!t.trim().isEmpty()) {
                list.add(t.trim());
            }
        }
        return list;
    }

    // tags 数组 → 逗号分隔字符串（存库）
    private String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        return String.join(",", tags);
    }
}
