<template>
  <div class="side-card hot-posts">
    <h3 class="side-title">热门推荐</h3>

    <ol class="hot-list">
      <li v-for="(post, index) in posts" :key="post.id" class="hot-item" @click="goDetail(post.id)">
        <!-- 序号徽标：前三名高亮 -->
        <span class="rank" :class="{ 'rank-top': index < 3 }">{{ index + 1 }}</span>

        <div class="hot-body">
          <p class="hot-title">{{ post.title }}</p>
          <span class="hot-views">{{ formatCount(post.views) }} 阅读</span>
        </div>
      </li>
    </ol>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import type { PostInfo } from '@/types/post'

defineProps<{ posts: PostInfo[] }>()

const router = useRouter()
function goDetail(id: number) {
  router.push(`/post/${id}`)
}

// 数字格式化：1234 -> 1.2k
function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.side-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  padding: 20px;
}

.side-title {
  margin: 0 0 14px;
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
}

.hot-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid #f0f2f5;
  cursor: pointer;
}

.hot-item:first-child {
  border-top: none;
  padding-top: 0;
}

/* 序号徽标 */
.rank {
  flex-shrink: 0;
  width: 22px;
  height: 22px;
  border-radius: 6px;
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 700;
  color: #8492a6;
  background: #f0f2f5;
}

.rank-top {
  color: #fff;
  background: #1d4e89;
}

.hot-body {
  min-width: 0;
}

.hot-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.5;
  color: #1f2d3d;
  /* 超出两行省略 */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s;
}

.hot-item:hover .hot-title {
  color: #1d4e89;
}

.hot-views {
  font-size: 12px;
  color: #8492a6;
}
</style>
