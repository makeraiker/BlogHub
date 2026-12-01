package com.example.blog_new.mapper;

import com.example.blog_new.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    /**
     * 插入文章，返回自增 id（通过 @Param("post") 绑定，useGeneratedKeys 回填）
     */
    int insert(Post post);

    /**
     * 根据 id 更新文章
     */
    int update(Post post);

    /**
     * 根据 id 查询文章（用于编辑回显，返回 Markdown 原文）
     */
    Post findById(@Param("id") Long id);

    /**
     * 查询所有文章（用于列表展示，返回渲染后的 HTML）
     */
    List<Post> selectAll();

    /**
     * 根据 id 查询文章详情：联查作者用户名
     */
    Post findDetailById(@Param("id") Long id);

    /**
     * 浏览量回刷：把 Redis 增量累加到 DB 的 view_count（权威总量）。
     * 幂等累加，传入 MySQL 原子递增，无需先查后写。
     */
    int incrementViewCount(@Param("id") Long id, @Param("delta") long delta);
}
