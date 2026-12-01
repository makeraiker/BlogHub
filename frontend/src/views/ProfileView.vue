<template>
  <div class="profile-page">
    <!-- 顶部导航栏 -->
    <HomeHeader />

    <main class="profile-main">
      <!-- 用户信息头部：封面 + 头像 + 统计 -->
      <ProfileHeader :user="user" />

      <div class="profile-content">
        <!-- 左侧：选项卡 + 内容 -->
        <div class="profile-left">
          <ProfileTabs v-model="activeTab" :tabs="tabs" />

          <!-- 文章列表 -->
          <PostList :posts="posts" />
        </div>

        <!-- 右侧：边栏组件 -->
        <aside class="profile-aside">
          <ProfileAbout :user="user" />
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
import { computed, ref } from 'vue'
import type { PostInfo } from '@/types/post'
import type { UserProfile } from '@/types/user'

import HomeHeader from '@/components/home/HomeHeader.vue'
import PostList from '@/components/home/PostList.vue'
import SideHotPosts from '@/components/home/SideHotPosts.vue'
import HomeFooter from '@/components/home/HomeFooter.vue'
import ProfileHeader from '@/components/profile/ProfileHeader.vue'
import ProfileTabs from '@/components/profile/ProfileTabs.vue'
import ProfileAbout from '@/components/profile/ProfileAbout.vue'
import {useUserStore} from "@/stores/user";

const userInfo = useUserStore().userInfo

const user: UserProfile = {
  username: userInfo?.username || '',
  avatar:userInfo?.avatar || '',
  cover:
    'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=dark%20blue%20abstract%20technology%20waves%20minimal%20elegant%20background&image_size=landscape_16_9',
  bio: '热爱分享的全栈开发者，记录关于代码与生活的思考。',
  location: '中国 · 上海',
  email: userInfo?.email || '',
  joinDate: '2025 年 3 月',
  posts: 128,
  followers: 2400,
  following: 186,
  likes: 9800,
  skills: ['Vue', 'TypeScript', 'Java', 'Spring Boot', 'MySQL', 'Redis'],
}

// ---------- 选项卡状态 ----------
const activeTab = ref('articles')

// 选项卡列表：Articles 数量取文章列表长度
const tabs = computed(() => [
  { key: 'articles', label: '我的文章', count: posts.length },
])

// 热门文章：按浏览量取前 5
const hotPosts = computed(() =>
  [...posts].sort((a, b) => b.views - a.views).slice(0, 5),
)

// ---------- 模拟数据：后续替换为后端接口返回 ----------
const posts: PostInfo[] = [
  {
    id: 1,
    title: 'Getting Started with Vue 3 Composition API',
    excerpt:
      'The Composition API changes how we structure Vue applications. In this article, we explore setup scripts, reactive state, composables and best practices for building maintainable components.',
    cover:
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20minimal%20workspace%20laptop%20coffee%20warm%20light%20photography&image_size=landscape_16_9',
    category: 'Frontend',
    tags: ['Vue', 'JavaScript', 'Tutorial'],
    author: 'Alex Chen',
    date: '2026-08-28',
    views: 3245,
    comments: 42,
  },
  {
    id: 2,
    title: 'Spring Boot 3 and Spring Security: A Practical Guide',
    excerpt:
      'Security is often an afterthought. Learn how to configure SecurityFilterChain, JWT authentication and method-level authorization in Spring Boot 3 with real-world examples.',
    cover:
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=abstract%20blue%20geometric%20technology%20background%20clean%20corporate&image_size=landscape_16_9',
    category: 'Backend',
    tags: ['Java', 'Spring Boot', 'Security'],
    author: 'Alex Chen',
    date: '2026-08-21',
    views: 5120,
    comments: 87,
  },
  {
    id: 3,
    title: 'MySQL Index Optimization: From Slow Queries to Milliseconds',
    excerpt:
      'A deep dive into B+ tree indexes, EXPLAIN analysis and composite index design. Includes a checklist you can apply to your own slow queries today.',
    cover:
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=server%20room%20data%20center%20blue%20lights%20depth%20of%20field&image_size=landscape_16_9',
    category: 'Database',
    tags: ['MySQL', 'Performance'],
    author: 'Alex Chen',
    date: '2026-08-14',
    views: 2876,
    comments: 31,
  },
  {
    id: 4,
    title: 'Designing REST APIs That Developers Actually Enjoy',
    excerpt:
      'Resource naming, status codes, pagination and versioning — the conventions that make an API feel effortless. With before/after examples from a real project.',
    cover:
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=blueprint%20architectural%20drawing%20desk%20creative%20minimal&image_size=landscape_16_9',
    category: 'Backend',
    tags: ['REST', 'API Design'],
    author: 'Alex Chen',
    date: '2026-08-07',
    views: 4109,
    comments: 56,
  },
]
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* 中间主区域 */
.profile-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 24px 48px;
  box-sizing: border-box;
}

/* 内容区：左列表 + 右边栏 */
.profile-content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 24px;
  align-items: start;
  margin-top: 24px;
}

/* 占位容器：与卡片风格保持一致 */
.tab-placeholder {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  padding: 24px 0;
}

/* 响应式：窄屏时边栏移到下方 */
@media (max-width: 900px) {
  .profile-content {
    grid-template-columns: 1fr;
  }
}
</style>
