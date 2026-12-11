<template>
  <section class="side-card hot-posts" aria-labelledby="hot-posts-title">
    <div class="side-heading">
      <h3 id="hot-posts-title" class="side-title">热门文章</h3>
      <span class="side-note">按阅读量</span>
    </div>

    <div v-if="loading" class="hot-loading" role="status">
      <span class="sr-only">正在加载热门文章</span>
      <span v-for="index in 4" :key="index" aria-hidden="true" />
    </div>

    <ol v-else-if="posts.length" class="hot-list">
      <li v-for="(post, index) in posts" :key="post.id">
        <RouterLink class="hot-item" :to="`/post/${post.id}`">
          <span class="rank" :class="{ 'rank-top': index < 3 }">{{ String(index + 1).padStart(2, '0') }}</span>
          <span class="hot-body">
            <span class="hot-title">{{ post.title }}</span>
            <span class="hot-views">{{ formatCount(post.views) }} 次阅读</span>
          </span>
          <el-icon class="hot-arrow"><ArrowRight /></el-icon>
        </RouterLink>
      </li>
    </ol>

    <p v-else class="hot-empty">热门文章会随阅读数据更新。</p>
  </section>
</template>

<script setup lang="ts">
import { ArrowRight } from '@element-plus/icons-vue'
import type { PostInfo } from '@/types/post'

withDefaults(defineProps<{ posts: PostInfo[]; loading?: boolean }>(), { loading: false })

function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.side-card {
  padding: 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.side-heading {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.side-title {
  font-size: 20px;
}

.side-note {
  color: var(--color-muted);
  font-size: 13px;
}

.hot-list {
  padding: 0;
  list-style: none;
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  min-height: 76px;
  padding: 16px 0;
  border-top: 1px solid var(--color-border);
}

.rank {
  flex-shrink: 0;
  padding-top: 2px;
  color: var(--color-muted);
  font-size: 14px;
  font-variant-numeric: tabular-nums;
}

.rank-top {
  color: var(--p-action);
}

.hot-body {
  min-width: 0;
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 6px;
}

.hot-title {
  display: -webkit-box;
  overflow: hidden;
  font-size: 15px;
  font-weight: 500;
  line-height: 1.55;
  transition: color 150ms var(--ease);
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.hot-views {
  color: var(--color-muted);
  font-size: 13px;
}

.hot-arrow {
  align-self: center;
  flex-shrink: 0;
  color: var(--p-action);
  opacity: 0;
  transform: translateX(-3px);
  transition:
    opacity 150ms var(--ease),
    transform 150ms var(--ease);
}

.hot-item:hover .hot-title {
  color: var(--p-action);
}

.hot-item:hover .hot-arrow {
  opacity: 1;
  transform: translateX(0);
}

.hot-empty {
  padding-block: 24px 8px;
  color: var(--color-muted);
  font-size: 14px;
}

.hot-loading {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 16px;
}

.hot-loading span {
  height: 48px;
  background: var(--p-surface);
  border-radius: 6px;
  animation: hot-pulse 1.6s ease-in-out infinite alternate;
}

@keyframes hot-pulse {
  from { opacity: 0.48; }
  to { opacity: 1; }
}

@media (prefers-reduced-motion: reduce) {
  .hot-loading span {
    animation: none;
  }
}
</style>
