package com.example.blog_new.config.securty;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtUtils jwtUtils;

    public SecurityConfig(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            // JWT 无状态模式：不使用 Session，每次请求凭 token 认证
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/register", "/login").permitAll()
                // 文章内嵌图代理：<img> 标签请求不带 Authorization header，必须放行
                .requestMatchers("/post/image/**").permitAll()
                // 首页文章列表：公开可读（未登录也能访问首页）
                .requestMatchers("/post/list").permitAll()
                // 热门文章榜：公开可读
                .requestMatchers("/post/hot").permitAll()
                // 文章详情：未登录也能浏览（仅 GET，更新接口仍需登录）
                .requestMatchers(HttpMethod.GET, "/post/{id}").permitAll()
                .anyRequest().authenticated()
            )
            // 在默认的用户名密码过滤器之前插入 JWT 过滤器
            .addFilterBefore(new JwtAuthenticationFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
