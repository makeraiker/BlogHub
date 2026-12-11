package com.example.blog_new.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.blog_new.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * UserMapper：继承 BaseMapper 获得内置 CRUD。
 * 自定义方法（install / findUserByUserName / updateAvatar）通过 XML 映射继续使用。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    void install(@Param("username") String username, @Param("password") String password);

    User findUserByUserName(@Param("username") String username);

    int updateAvatar(@Param("username") String username, @Param("avatar") String avatar);
}
