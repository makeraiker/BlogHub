package com.example.blog_new.controller;

import com.example.blog_new.entity.dto.PostDetailDto;
import com.example.blog_new.entity.dto.PostEditDto;
import com.example.blog_new.entity.dto.PostListItemDto;
import com.example.blog_new.entity.dto.PostRequest;
import com.example.blog_new.service.IMinioService;
import com.example.blog_new.service.IPostService;
import com.example.blog_new.vo.ResponseMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@RestController
public class PostController {

    private final IMinioService minioService;
    private final IPostService postService;

    public PostController(IMinioService minioService, IPostService postService) {
        this.minioService = minioService;
        this.postService = postService;
    }

    /**
     * 创建文章
     */
    @PostMapping("/post")
    public ResponseMessage<Long> createPost(@RequestBody PostRequest req) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return postService.createPost(username, req);
    }

    /**
     * 更新文章
     */
    @PutMapping("/post/{id}")
    public ResponseMessage<Void> updatePost(@PathVariable Long id, @RequestBody PostRequest req) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return postService.updatePost(username, id, req);
    }

    /**
     * 获取文章用于编辑：返回 Markdown 原文
     */
    @GetMapping("/post/{id}/edit")
    public ResponseMessage<PostEditDto> getPostForEdit(@PathVariable Long id) {
        return postService.getPostForEdit(id);
    }

    /**
     * 编辑器内图片上传
     * 返回稳定的后端代理 URL（永不过期），直接存入 Markdown，无需转换
     */
    @PostMapping("/post/upload-img")
    public ResponseMessage<String> uploadImage(@RequestParam("file") MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        if (file == null || file.isEmpty()) {
            return ResponseMessage.fail(501, "文件为空", null);
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseMessage.fail(501, "仅支持上传图片文件", null);
        }

        String objectName = minioService.uploadFile(file);
        // 返回后端代理地址，前端直接用、可长期存库
        return ResponseMessage.success("/api/post/image/" + objectName);
    }

    /**
     * 图片代理：从 MinIO 流式输出到浏览器
     * 路径格式 /post/image/{objectKey}，objectKey 如 avatar/xxx.jpg
     * 这样 Markdown 里存的地址永不过期，展示时后端实时代理。
     * 注意：必须用 {*objectKey}（PathPattern 的剩余变量）才能跨多层路径捕获
     * 嵌套的 objectKey；{objectKey:.+} 在 Spring Boot 3 的 PathPatternParser 下
     * 无法匹配含子目录的 objectKey。
     */
    @GetMapping("/post/image/{*objectKey}")
    public void getImage(@PathVariable String objectKey, HttpServletResponse response) {
        // {*objectKey} 作为剩余路径变量时可能带上前导斜杠，归一化后统一处理
        if (objectKey.startsWith("/")) {
            objectKey = objectKey.substring(1);
        }
        // 防越权：禁止相对路径与父目录回溯
        if (objectKey.contains("..")) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try (InputStream is = minioService.getObject(objectKey)) {
            String contentType = minioService.getContentType(objectKey);
            response.setContentType(contentType != null ? contentType : "application/octet-stream");
            response.setHeader("Cache-Control", "public, max-age=604800"); // 浏览器缓存 7 天
            StreamUtils.copy(is, response.getOutputStream());
            response.flushBuffer();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @GetMapping("/post/list")
    public ResponseMessage<List<PostListItemDto>> getPostList() {
        return postService.getPostList();
    }

    /**
     * 热门文章（按浏览量排序）
     */
    @GetMapping("/post/hot")
    public ResponseMessage<List<PostListItemDto>> getHotPosts(@RequestParam(defaultValue = "5") int limit) {
        return postService.getHotPosts(limit);
    }

    /**
     * 文章详情（详情页浏览）：返回 Markdown 原文，并记录一次浏览（按 IP 去重）
     */
    @GetMapping("/post/{id}")
    public ResponseMessage<PostDetailDto> getPostDetail(@PathVariable Long id, HttpServletRequest request) {
        String clientIp = resolveClientIp(request);
        return postService.getPostDetail(id, clientIp);
    }

    /** 从请求中解析客户端真实 IP（兼容反向代理的 X-Forwarded-For） */
    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
