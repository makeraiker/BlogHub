package com.example.blog_new.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 首页文章列表项：字段与前端 PostInfo 类型对应
 * views/comments 暂无数据来源，默认 0，后续按需扩展
 */
@Setter
@Getter
public class PostListItemDto {
    private Long id;
    private String title;
    private String excerpt;
    private String cover;
    private String category;
    private List<String> tags;
    private String author;
    private String date;        // yyyy-MM-dd
    private Integer views;
    private Integer comments;
}
