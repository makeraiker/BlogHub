<template>
  <div class="post-list">
    <div v-if="loading" class="skeleton-list" role="status">
      <span class="sr-only">正在加载文章</span>
      <div v-for="index in 3" :key="index" class="post-skeleton" aria-hidden="true">
        <div class="skeleton-cover" />
        <div class="skeleton-body">
          <span class="skeleton-line short" />
          <span class="skeleton-line title" />
          <span class="skeleton-line" />
          <span class="skeleton-line medium" />
        </div>
      </div>
    </div>

    <TransitionGroup v-else-if="posts.length" name="post-items" tag="div" class="post-items">
      <PostCard v-for="post in pagedPosts" :key="post.id" :post="post" />
    </TransitionGroup>

    <div v-else class="empty-state">
      <span class="empty-icon" aria-hidden="true"><el-icon :size="28"><Search /></el-icon></span>
      <h3>{{ loadError ? '文章列表暂不可用' : hasFilter ? '没有找到匹配的文章' : '这里还没有文章' }}</h3>
      <p>{{ loadError ? '使用上方“重新加载”再试一次。' : hasFilter ? '换一个关键词或分类，也许会有新的发现。' : '发布第一篇文章后，它会出现在这里。' }}</p>
      <el-button v-if="hasFilter" @click="emit('clear-filter')">清除筛选</el-button>
    </div>

    <div v-if="!loading && posts.length > pageSize" class="pagination">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="posts.length"
        layout="prev, pager, next"
        background
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { Search } from '@element-plus/icons-vue'
import type { PostInfo } from '@/types/post'
import PostCard from './PostCard.vue'

const props = withDefaults(
  defineProps<{
    posts: PostInfo[]
    loading?: boolean
    hasFilter?: boolean
    loadError?: string
  }>(),
  {
    loading: false,
    hasFilter: false,
    loadError: '',
  },
)

const emit = defineEmits<{ 'clear-filter': [] }>()
const page = ref(1)
const pageSize = 4

const pagedPosts = computed(() => {
  const start = (page.value - 1) * pageSize
  return props.posts.slice(start, start + pageSize)
})

watch(
  () => props.posts.length,
  () => {
    page.value = 1
  },
)
</script>

<style scoped>
.post-list,
.post-items,
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.post-items {
  position: relative;
}

.post-items-enter-active,
.post-items-leave-active,
.post-items-move {
  transition:
    opacity 200ms var(--ease),
    transform 200ms var(--ease);
}

.post-items-enter-from,
.post-items-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

.post-items-leave-active {
  position: absolute;
  width: 100%;
}

.empty-state {
  min-height: 360px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  text-align: center;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.empty-icon {
  display: grid;
  width: 56px;
  height: 56px;
  margin-bottom: 20px;
  place-items: center;
  color: var(--p-action);
  background: var(--el-color-primary-light-9);
  border-radius: 50%;
}

.empty-state h3 {
  font-size: 24px;
}

.empty-state p {
  max-width: 32em;
  margin-top: 8px;
  color: var(--color-muted);
}

.empty-state .el-button {
  margin-top: 24px;
}

.post-skeleton {
  min-height: 250px;
  display: grid;
  grid-template-columns: 240px 1fr;
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.skeleton-cover,
.skeleton-line {
  background: var(--p-surface);
  animation: skeleton-pulse 1.6s ease-in-out infinite alternate;
}

.skeleton-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 32px 28px;
}

.skeleton-line {
  width: 100%;
  height: 14px;
  border-radius: 4px;
}

.skeleton-line.short { width: 28%; }
.skeleton-line.title { width: 72%; height: 26px; margin-block: 4px; }
.skeleton-line.medium { width: 82%; }

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  overflow-x: auto;
  padding: 4px;
}

@keyframes skeleton-pulse {
  from { opacity: 0.48; }
  to { opacity: 1; }
}

@media (max-width: 640px) {
  .post-skeleton {
    grid-template-columns: 1fr;
  }

  .skeleton-cover {
    height: 190px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .skeleton-cover,
  .skeleton-line {
    animation: none;
  }
}
</style>
