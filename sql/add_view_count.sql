-- 浏览量计数器：给 blog_post 表增加 view_count 字段
-- 存量数据默认 0，之后由定时任务把 Redis 增量回刷到此字段
ALTER TABLE blog_post ADD COLUMN view_count BIGINT NOT NULL DEFAULT 0 COMMENT '浏览量(Redis增量回刷的权威总量)';