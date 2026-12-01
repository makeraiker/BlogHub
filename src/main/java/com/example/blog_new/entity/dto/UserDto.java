package com.example.blog_new.entity.dto;

import com.example.blog_new.entity.User;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDto {
    private String username;
    private String avatar;

    public UserDto(User user) {
        this.username = user.getUsername();
        this.avatar = user.getAvatar();
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "username='" + username + '\'' +
                ", avatar='" + avatar + '\'' +
                '}';
    }
}
