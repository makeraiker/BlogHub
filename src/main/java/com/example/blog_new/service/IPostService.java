package com.example.blog_new.service;

import com.example.blog_new.entity.dto.PostDetailDto;
import com.example.blog_new.entity.dto.PostEditDto;
import com.example.blog_new.entity.dto.PostListItemDto;
import com.example.blog_new.entity.dto.PostRequest;
import com.example.blog_new.vo.ResponseMessage;

import java.util.List;

public interface IPostService {

    /**
     * 创建文章
     * @param username 当前登录用户名
     * @param req 文章内容
     * @return 新文章 id
     */
    ResponseMessage<Long> createPost(String username, PostRequest req);

    /**
     * 更新文章
     * @param username 当前登录用户名（用于校验作者）
     * @param id 文章 id
     * @param req 更新内容
     */
    ResponseMessage<Void> updatePost(String username, Long id, PostRequest req);

    /**
     * 获取文章用于编辑（返回 Markdown 原文）
     * @param id 文章 id
     */
    ResponseMessage<PostEditDto> getPostForEdit(Long id);

    /**
     * 已发布文章列表（首页）
     */
    ResponseMessage<List<PostListItemDto>> getPostList();

    /**
     * 文章详情（详情页浏览），同时记录一次浏览（按 IP 去重）
     * @param id 文章 id
     * @param clientIp 客户端 IP，用于浏览量去重
     */
    ResponseMessage<PostDetailDto> getPostDetail(Long id, String clientIp);

    /**
     * 热门文章（按浏览量排序）
     * @param limit 返回条数
     */
    ResponseMessage<List<PostListItemDto>> getHotPosts(int limit);
}
