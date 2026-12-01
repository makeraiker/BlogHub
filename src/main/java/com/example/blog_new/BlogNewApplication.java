package com.example.blog_new;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BlogNewApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlogNewApplication.class, args);
    }

}
