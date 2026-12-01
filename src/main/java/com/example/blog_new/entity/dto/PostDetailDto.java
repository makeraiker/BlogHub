package com.example.blog_new.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 文章详情 DTO：详情页展示
 * content 为 Markdown 原文，前端用 md-editor-v3 的 MdPreview 渲染
 * cover 为后端代理 URL（可直接展示）
 */
@Setter
@Getter
public class PostDetailDto {
    private Long id;
    private String title;
    private String content;
    private String excerpt;
    private String cover;
    private String category;
    private List<String> tags;
    private Integer views;       // 浏览量
    private String author;
    private String date;         // yyyy-MM-dd
}