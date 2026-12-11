package com.example.blog_new.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.blog_new.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PostMapper：继承 BaseMapper 获得内置 CRUD（insert/deleteById/updateById/selectById...）
 * 自定义方法通过 XML 映射继续使用，互不干扰。
 *
 * 注意：这里故意不自定义 insert 方法，直接用 BaseMapper.insert(Post)。
 * 原来的 update(Post) 保留（语义是"更新除 create_time / view_count 外的全部字段并刷新 update_time"，
 * 而 BaseMapper.updateById 是全字段覆盖，两者不同）。
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 根据 id 更新文章（自定义：只更新业务字段 + 自动刷 update_time）
     */
    int update(Post post);

    /**
     * 根据 id 查询文章（用于编辑回显，返回 Markdown 原文）
     */
    Post findById(@Param("id") Long id);

    /**
     * 查询所有文章（用于列表展示）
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

    /**
     * 获取所有已发布文章的 id 和浏览量，用于热门榜预热。
     * 返回的 Post 对象仅填 id 和 viewCount 两个字段。
     */
    List<Post> selectAllViewCounts();
}
