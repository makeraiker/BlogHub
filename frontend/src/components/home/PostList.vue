<template>
  <div class="post-list">
    <!-- 空状态 -->
    <el-empty v-if="posts.length === 0" description="暂无文章" />

    <!-- 文章卡片 -->
    <PostCard v-for="post in pagedPosts" :key="post.id" :post="post" />

    <!-- 分页 -->
    <div v-if="posts.length > pageSize" class="pagination">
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
import type { PostInfo } from '@/types/post'
import PostCard from './PostCard.vue'

const props = defineProps<{ posts: PostInfo[] }>()

// 分页状态
const page = ref(1)
const pageSize = 4

// 当前页的文章切片
const pagedPosts = computed(() => {
  const start = (page.value - 1) * pageSize
  return props.posts.slice(start, start + pageSize)
})

// 筛选条件变化时回到第一页
watch(
  () => props.posts.length,
  () => {
    page.value = 1
  },
)
</script>

<style scoped>
.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}
</style>
