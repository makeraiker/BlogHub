package com.example.blog_new.service.impl;

import com.example.blog_new.config.securty.JwtUtils;
import com.example.blog_new.entity.User;
import com.example.blog_new.entity.dto.UserDto;
import com.example.blog_new.mapper.UserMapper;
import com.example.blog_new.service.IUserService;
import com.example.blog_new.vo.ResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public ResponseMessage<Void> register(String username, String password) {
        User user = userMapper.findUserByUserName(username);
        if (user != null) {
            return ResponseMessage.fail(501,"用户名已存在",null);
        }
        userMapper.install(username,passwordEncoder.encode(password));
        return ResponseMessage.success();
    }

    @Override
    public ResponseMessage<String> login(String username, String password) {
        User user = userMapper.findUserByUserName(username);
        if (user == null) {
            return ResponseMessage.fail(502,"用户名不存在",null);
        }
        if (!passwordEncoder.matches(password,user.getPassword())) {
            return ResponseMessage.fail(503,"密码错误",null);
        }
        return ResponseMessage.success(jwtUtils.generateToken(user.getUsername()));
    }

    @Override
    public ResponseMessage<String> updateAvatar(String username, String avatar) {
        int rows = userMapper.updateAvatar(username, avatar);
        if (rows == 0) {
            return ResponseMessage.fail(504,"用户不存在",null);
        }
        // data 返回新头像地址，前端直接用于展示
        return ResponseMessage.success(avatar);
    }

    @Override
    public UserDto getUserInfo(String username) {
        User user = userMapper.findUserByUserName(username);
        UserDto userDto = new UserDto(user);
        return userDto;
    }
}
