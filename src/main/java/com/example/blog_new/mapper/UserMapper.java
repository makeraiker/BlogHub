package com.example.blog_new.mapper;

import com.example.blog_new.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    void install(@Param("username") String username, @Param("password") String password);

    User findUserByUserName(@Param("username") String username);

    int updateAvatar(@Param("username") String username, @Param("avatar") String avatar);
}
