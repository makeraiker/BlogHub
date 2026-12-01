package com.example.blog_new.controller;

import com.example.blog_new.entity.dto.UserDto;
import com.example.blog_new.service.IMinioService;
import com.example.blog_new.service.IUserService;
import com.example.blog_new.vo.ResponseMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class UserController {

    private final IUserService userService;
    private final IMinioService minioService;

    public UserController(IUserService userService, IMinioService minioService) {
        this.userService = userService;
        this.minioService = minioService;
    }

    @PostMapping("/register")
    public ResponseMessage<Void> register(@RequestBody Map<String, String> body) {
        return userService.register(body.get("username"), body.get("password"));
    }

    /**
     * 登录
     * @return  返回 JWT 令牌
     */
    @PostMapping("/login")
    public ResponseMessage<String> login(@RequestBody Map<String, String> body) {
        return userService.login(body.get("username"), body.get("password"));
    }

    /**
     * 上传头像
     * 前端经 Vite 代理 /api/user/avatar -> /user/avatar
     * 用户名从 JWT 中解析，不信任前端传参
     */
    @PostMapping("/user/avatar")
    public ResponseMessage<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // JWT 过滤器校验通过后，用户名已写入 SecurityContext（未登录请求已被拦截）
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        if (file == null || file.isEmpty()) {
            return ResponseMessage.fail(501, "文件为空", null);
        }
        // 仅允许图片类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseMessage.fail(501, "仅支持上传图片文件", null);
        }

        // 上传到 MinIO，失败时抛出异常由全局异常处理器统一处理
        String objectName = minioService.uploadFile(file);

        // 库内持久化对象名（短、不过期）
        ResponseMessage<String> result = userService.updateAvatar(username, objectName);
        if (result.getStatusCode() != 200) {
            return result;
        }
        // 返回新头像的预签名地址供前端立即展示
        return ResponseMessage.success(minioService.getPresignedUrl(objectName));
    }

    @GetMapping("/user/info")
    public ResponseMessage<UserDto> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserDto userDto = userService.getUserInfo(username);
        userDto.setAvatar(minioService.getPresignedUrl(userDto.getAvatar()));
        return ResponseMessage.success(userDto);
    }
}
