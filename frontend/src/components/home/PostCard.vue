<template>
  <article class="post-card" @click="goDetail">
    <!-- 封面图 -->
    <div class="cover">
      <img :src="post.cover" :alt="post.title" loading="lazy" />
    </div>

    <!-- 内容区 -->
    <div class="body">
      <div class="meta-top">
        <el-tag size="small" effect="dark" type="primary">{{ post.category }}</el-tag>
        <span class="date">{{ post.date }}</span>
      </div>

      <h3 class="title">{{ post.title }}</h3>
      <p class="excerpt">{{ post.excerpt }}</p>

      <div class="meta-bottom">
        <el-avatar :size="24" class="author-avatar">{{ post.author.charAt(0) }}</el-avatar>
        <span class="author">{{ post.author }}</span>
        <span class="spacer" />
        <span class="stat">{{ formatCount(post.views) }} 阅读</span>
        <span class="stat">{{ post.comments }} 评论</span>
      </div>

      <div class="tags">
        <el-tag
          v-for="tag in post.tags"
          :key="tag"
          size="small"
          type="info"
          effect="plain"
        >
          {{ tag }}
        </el-tag>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { PostInfo } from '@/types/post'

const props = defineProps<{ post: PostInfo }>()
const router = useRouter()

// 点击文章卡片进入详情页
function goDetail() {
  router.push(`/post/${props.post.id}`)
}

// 数字格式化：1234 -> 1.2k
function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.post-card {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.post-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(15, 42, 67, 0.12);
}

/* 封面：左侧固定宽度 */
.cover {
  flex: 0 0 240px;
  border-radius: 8px;
  overflow: hidden;
}

.cover img {
  width: 100%;
  height: 100%;
  min-height: 160px;
  object-fit: cover;
  display: block;
}

/* 内容：右侧自适应 */
.body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.meta-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.date {
  font-size: 13px;
  color: #8492a6;
}

.title {
  margin: 0 0 8px;
  font-size: 19px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1.4;
}

.post-card:hover .title {
  color: #1d4e89;
}

.excerpt {
  margin: 0 0 12px;
  font-size: 14px;
  line-height: 1.7;
  color: #5a6a7e;
  /* 超出两行省略 */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 底部：作者 + 统计 */
.meta-bottom {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #8492a6;
}

.author-avatar {
  background: #1d4e89;
  font-size: 12px;
}

.author {
  color: #4a5a6e;
}

.spacer {
  flex: 1;
}

.stat {
  white-space: nowrap;
}

/* 标签行 */
.tags {
  display: flex;
  gap: 6px;
  margin-top: 10px;
}

/* 窄屏：封面移到上方 */
@media (max-width: 640px) {
  .post-card {
    flex-direction: column;
  }

  .cover {
    flex: none;
  }

  .cover img {
    min-height: 0;
    height: 180px;
  }
}
</style>
