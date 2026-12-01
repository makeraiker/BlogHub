package com.example.blog_new.service;

import com.example.blog_new.entity.dto.UserDto;
import com.example.blog_new.vo.ResponseMessage;

public interface IUserService {

    /**
     * 用户注册
     */
    ResponseMessage<Void> register(String username, String password);

    /**
     * 用户登录
     */
    ResponseMessage<String> login(String username, String password);

    /**
     * 更新用户头像（avatar 传 MinIO 对象名，不是访问 URL）
     */
    ResponseMessage<String> updateAvatar(String username, String avatar);

    /**
     * 获取用户信息
     */
    UserDto getUserInfo(String username);
}
