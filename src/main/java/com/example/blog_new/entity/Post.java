package com.example.blog_new.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 文章实体：对应 blog_post 表
 * 注意：cover 存 MinIO objectKey（短路径），不存预签名 URL
 * tags 存逗号分隔字符串，展示时再拆分
 */
@TableName("blog_post")
public class Post {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer authorId;       // 作者用户 id
    private String title;
    private String content;         // Markdown 原文
    private String excerpt;         // 摘要
    private String cover;           // 封面 objectKey
    private String category;
    private String tags;            // 标签，逗号分隔
    private Integer status;         // 0:草稿 1:已发布
    private Long viewCount;         // 浏览量(权威总量，来自 DB 基线 + Redis 增量回刷)
    /** 自动填充：插入时 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /** 自动填充：插入 + 更新时 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getAuthorId() { return authorId; }
    public void setAuthorId(Integer authorId) { this.authorId = authorId; }

    /** 联查 blog_user 得到的作者用户名（非表字段，MP 查询时忽略） */
    @TableField(exist = false)
    private String authorName;

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getExcerpt() { return excerpt; }
    public void setExcerpt(String excerpt) { this.excerpt = excerpt; }

    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", authorId=" + authorId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", status=" + status +
                '}';
    }
}
