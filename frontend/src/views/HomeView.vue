<template>
  <div class="home-page">
    <!-- 顶部导航栏 -->
    <HomeHeader :res="route.query.res as Record<string, any> | undefined"/>

    <!-- Hero 横幅：标语 + 搜索 -->
    <HomeBanner v-model="keyword" />

    <main class="home-main">
      <!-- 分类筛选导航 -->
      <CategoryNav v-model="activeCategory" :categories="categories" />

      <div class="home-content">
        <!-- 左侧：文章列表 -->
        <PostList class="home-list" :posts="filteredPosts" />

        <!-- 右侧：边栏组件 -->
        <aside class="home-aside">
          <SideProfile />
          <SideHotPosts :posts="hotPosts" />
        </aside>
      </div>
    </main>

    <!-- 页脚 -->
    <HomeFooter />

    <!-- 返回顶部 -->
    <el-backtop :right="40" :bottom="40" />
  </div>
</template>

<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import type { PostInfo } from '@/types/post'
import { useRoute } from 'vue-router'
import { getPostList, getHotPosts } from '@/api/post'

import HomeHeader from '@/components/home/HomeHeader.vue'
import HomeBanner from '@/components/home/HomeBanner.vue'
import CategoryNav from '@/components/home/CategoryNav.vue'
import PostList from '@/components/home/PostList.vue'
import SideProfile from '@/components/home/SideProfile.vue'
import SideHotPosts from '@/components/home/SideHotPosts.vue'
import HomeFooter from '@/components/home/HomeFooter.vue'

const route = useRoute()

// ---------- 搜索与分类状态 ----------
const keyword = ref('')
const activeCategory = ref('All')

// 分类列表：取自文章数据去重，首位固定 All
const categories = computed(() => [
  'All',
  ...new Set(posts.value.map((p) => p.category)),
])

// 按分类 + 关键词过滤文章
const filteredPosts = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return posts.value.filter((p) => {
    const matchCategory = activeCategory.value === 'All' || p.category === activeCategory.value
    const matchKeyword = !kw || p.title.toLowerCase().includes(kw)
    return matchCategory && matchKeyword
  })
})

// 热门文章：走后端 /post/hot 接口（按浏览量排序）
const hotPosts = ref<PostInfo[]>([])

const posts = ref<PostInfo[]>([])
onMounted(async () => {
  // 并发加载：文章列表 + 热门榜
  const [listRes, hotRes] = await Promise.allSettled([getPostList(), getHotPosts(5)])
  if (listRes.status === 'fulfilled' && listRes.value.statusCode === 200) {
    posts.value = listRes.value.data ?? []
  } else {
    console.error('加载文章列表失败:', listRes)
  }
  if (hotRes.status === 'fulfilled' && hotRes.value.statusCode === 200) {
    hotPosts.value = hotRes.value.data ?? []
  } else {
    // 接口失败时退回用列表内浏览量排序兜底
    hotPosts.value = [...posts.value].sort((a, b) => b.views - a.views).slice(0, 5)
  }
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* 中间主区域 */
.home-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 24px 48px;
  box-sizing: border-box;
}

/* 内容区：左列表 + 右边栏 */
.home-content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 24px;
  align-items: start;
}

/* 响应式：窄屏时边栏移到下方 */
@media (max-width: 900px) {
  .home-content {
    grid-template-columns: 1fr;
  }
}
</style>
