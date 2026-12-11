<template>
  <header class="home-header nav">
    <div class="header-inner content-wrap wrap">
      <a class="skip-link" href="#main-content">跳到主要内容</a>
      <button class="brand" type="button" aria-label="返回 BlogHub 首页" @click="routerHome">
        <span class="brand-mark" aria-hidden="true" />
        <span class="brand-name">BlogHub</span>
      </button>

      <nav
        id="primary-navigation"
        class="nav-links"
        :class="{ 'is-open': isMenuOpen }"
        aria-label="主要导航"
      >
        <button
          class="nav-link"
          :class="{ active: route.name === 'home' && !route.hash }"
          :aria-current="route.name === 'home' && !route.hash ? 'page' : undefined"
          type="button"
          @click="routerHome"
        >
          <span>首页</span>
        </button>
        <button
          class="nav-link"
          :class="{ active: route.name === 'home' && route.hash === '#articles' }"
          type="button"
          @click="routerArticles"
        >
          <span>文章</span>
        </button>

        <div class="mobile-actions">
          <button v-if="isLogin" class="mobile-profile" type="button" @click="routerProfilePage">
            <el-avatar :size="40" class="user-avatar" :src="avatarUrl">{{ avatarText }}</el-avatar>
            <span>{{ userStore.userInfo?.username || '我的主页' }}</span>
          </button>
          <el-button v-if="isLogin" type="primary" @click="routerPostCreatePage">写文章</el-button>
          <el-button v-else type="primary" @click="routerLoginPage">登录 BlogHub</el-button>
          <el-button v-if="isLogin" text @click="logout">退出登录</el-button>
        </div>
      </nav>

      <div class="actions">
        <el-button v-if="isLogin" type="primary" class="write-btn" @click="routerPostCreatePage">
          <el-icon><EditPen /></el-icon>
          <span>写文章</span>
        </el-button>
        <el-button v-else class="login-btn" @click="routerLoginPage">登录</el-button>

        <el-dropdown v-if="isLogin" trigger="click" @command="handleCommand">
          <button class="avatar-button" type="button" aria-label="打开个人菜单">
            <el-avatar :size="38" class="user-avatar" :src="avatarUrl">{{ avatarText }}</el-avatar>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <span class="dd-item"><el-icon><User /></el-icon>我的主页</span>
              </el-dropdown-item>
              <el-dropdown-item command="admin">
                <span class="dd-item"><el-icon><EditPen /></el-icon>写文章</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <span class="dd-item danger"><el-icon><SwitchButton /></el-icon>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <button
        class="menu-toggle"
        type="button"
        aria-label="打开或关闭导航菜单"
        :aria-expanded="isMenuOpen"
        aria-controls="primary-navigation"
        @click="isMenuOpen = !isMenuOpen"
      >
        <el-icon :size="22"><Close v-if="isMenuOpen" /><Menu v-else /></el-icon>
      </button>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Close, EditPen, Menu, SwitchButton, User } from '@element-plus/icons-vue'
import router from '@/router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const isLogin = computed(() => !!userStore.token)
const avatarUrl = computed(() => userStore.userInfo?.avatar || '')
const avatarText = computed(() =>
  userStore.userInfo?.username ? userStore.userInfo.username.charAt(0).toUpperCase() : 'A',
)
const isMenuOpen = ref(false)

function closeMenu() {
  isMenuOpen.value = false
}

function routerHome() {
  closeMenu()
  router.push({ name: 'home' })
}

function routerArticles() {
  closeMenu()
  router.push({ name: 'home', hash: '#articles' })
}

function routerLoginPage() {
  closeMenu()
  router.push({ name: 'login' })
}

function routerProfilePage() {
  closeMenu()
  router.push({ name: 'profile' })
}

function routerPostCreatePage() {
  closeMenu()
  router.push({ name: 'post-create' })
}

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  closeMenu()
  router.push({ name: 'home' })
}

function handleCommand(command: string) {
  if (command === 'profile') routerProfilePage()
  if (command === 'admin') routerPostCreatePage()
  if (command === 'logout') logout()
}

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') closeMenu()
}

watch(isMenuOpen, (open) => {
  document.body.style.overflow = open ? 'hidden' : ''
})

watch(
  () => route.fullPath,
  () => closeMenu(),
)

onMounted(() => document.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => {
  document.removeEventListener('keydown', onKeydown)
  document.body.style.overflow = ''
})
</script>

<style scoped>
.home-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--nav-height);
  background: var(--color-background);
  border-bottom: 1px solid var(--color-border);
}

.header-inner {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 48px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-height: 44px;
  padding: 0;
  background: transparent;
  cursor: pointer;
}

.brand-mark {
  position: relative;
  width: 32px;
  height: 32px;
  border: 1px solid var(--color-border-strong);
  border-radius: 50%;
  transition: background-color 150ms var(--ease);
}

.brand-mark::before {
  content: '';
  position: absolute;
  inset: 6px;
  border: 2px solid var(--p-ink);
  border-right-color: transparent;
  border-bottom-color: transparent;
  border-radius: 50%;
  transform: rotate(45deg);
}

.brand:hover .brand-mark {
  background: var(--color-surface);
}

.brand-name {
  font-family: var(--font-display);
  font-size: 21px;
  font-weight: 500;
  letter-spacing: -0.035em;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
}

.nav-link {
  position: relative;
  min-height: 44px;
  padding: 0;
  color: var(--color-muted);
  background: transparent;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: color 150ms var(--ease);
}

.nav-link::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 5px;
  left: 0;
  height: 1px;
  background: currentColor;
  transform: scaleX(0);
  transform-origin: right;
  transition: transform 150ms var(--ease);
}

.nav-link:hover,
.nav-link.active {
  color: var(--p-ink);
}

.nav-link:hover::after,
.nav-link.active::after {
  transform: scaleX(1);
  transform-origin: left;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.write-btn {
  display: inline-flex;
  gap: 8px;
}

.avatar-button {
  display: grid;
  width: 44px;
  height: 44px;
  padding: 3px;
  place-items: center;
  background: transparent;
  border-radius: 50%;
  cursor: pointer;
}

.user-avatar {
  color: var(--p-action-ink);
  background: var(--p-action);
  font-weight: 500;
}

.dd-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.dd-item.danger {
  color: var(--el-color-danger);
}

.menu-toggle {
  display: none;
  width: 44px;
  height: 44px;
  padding: 0;
  place-items: center;
  color: var(--p-ink);
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  cursor: pointer;
}

.mobile-actions {
  display: none;
}

@media (max-width: 900px) {
  .header-inner {
    gap: 16px;
  }

  .menu-toggle {
    display: grid;
  }

  .nav-links {
    position: fixed;
    top: var(--nav-height);
    right: 0;
    bottom: 0;
    left: 0;
    z-index: 99;
    display: flex;
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
    padding: 40px var(--gut);
    overflow-y: auto;
    visibility: hidden;
    background: var(--color-background);
    opacity: 0;
    transform: translateY(-6px);
    transition:
      opacity 200ms var(--ease),
      transform 200ms var(--ease),
      visibility 200ms;
  }

  .nav-links.is-open {
    visibility: visible;
    opacity: 1;
    transform: translateY(0);
  }

  .nav-link {
    min-height: 56px;
    text-align: left;
    font-size: 24px;
  }

  .nav-link::after {
    display: none;
  }
}

@media (max-width: 639px) {
  .actions {
    display: none;
  }

  .menu-toggle {
    margin-left: auto;
  }

  .mobile-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid var(--color-border);
  }

  .mobile-actions :deep(.el-button) {
    width: 100%;
    margin: 0;
  }

  .mobile-profile {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 56px;
    padding: 0;
    text-align: left;
    background: transparent;
    cursor: pointer;
  }
}

@media (prefers-reduced-motion: reduce) {
  .brand-mark::before {
    transform: rotate(45deg);
  }
}
</style>
