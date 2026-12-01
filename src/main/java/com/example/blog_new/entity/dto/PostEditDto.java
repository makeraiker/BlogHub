package com.example.blog_new.entity.dto;

import java.util.List;

/**
 * 文章编辑回显 DTO：返回给前端编辑器
 * - tags 拆分为数组
 * - cover 由后端转为预签名 URL（编辑时可直接预览）
 * - content 为 Markdown 原文
 */
public class PostEditDto {
    private Long id;
    private String title;
    private String content;
    private String excerpt;
    private String cover;
    private String category;
    private List<String> tags;
    private String status;     // "draft" 或 "published"

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
