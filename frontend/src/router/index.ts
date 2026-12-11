import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior(to, _from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, top: 88, behavior: 'auto' }
    return { top: 0, behavior: 'auto' }
  },
  routes: [
    {
      path: '/',
      redirect: '/home',
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('@/views/HomeView.vue'),
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginAndRegister.vue'),
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/views/ProfileView.vue'),
    },
    {
      path: '/post/create',
      name: 'post-create',
      component: () => import('@/views/PostEditor.vue'),
    },
    {
      path: '/post/edit',
      name: 'post-edit',
      component: () => import('@/views/PostEditor.vue'),
    },
    {
      path: '/post/:id',
      name: 'post-detail',
      component: () => import('@/views/PostDetail.vue'),
    },
  ],
})

// 前端路由守卫：白名单内的页面（登录页、主页、文章详情页）公开访问，其余未登录一律跳回登录页
const publicPages = ['login', 'home', 'post-detail']

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (userStore.token && !userStore.userInfo) {
    // 有 token 但还没用户信息（首次打开 / 刷新页面）→ 拉一次
    await userStore.fetchUserInfo()
  }

  const isPublic = publicPages.includes(to.name as string)
  if (!isPublic && !userStore.token) {
    // 非白名单页面且未登录 → 跳登录页，并记住来源方便登录后跳回
    return { path: '/login', query: { redirect: to.fullPath } }
  }
})

export default router
