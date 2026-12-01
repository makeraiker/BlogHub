package com.example.blog_new.entity.dto;

import java.util.List;

/**
 * 文章创建/更新请求参数
 * 前端 JSON 提交，tags 为字符串数组
 */
public class PostRequest {
    private String title;
    private String content;
    private String excerpt;
    private String cover;       // 封面代理 URL（前端先上传拿到）
    private String category;
    private List<String> tags;  // 标签数组
    private String status;      // "draft" 或 "published"

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getExcerpt() { return excerpt; }
    public void setExcerpt(String excerpt) { this.excerpt = excerpt; }

    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
