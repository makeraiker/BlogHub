<template>
  <header class="home-header">
    <div class="header-inner">
      <!-- 左侧：品牌标识（点击返回首页） -->
      <div class="brand" @click="routerHome">
        <span class="brand-mark">B</span>
        <span class="brand-name">BlogHub</span>
      </div>

      <!-- 中部：导航菜单 -->
      <nav class="nav-links">
        <span class="nav-link active" @click="routerHome">首页</span>
        <span class="nav-link" @click="routerHome">文章</span>
      </nav>

      <!-- 右侧：操作区 -->
      <div class="actions">
        <!-- 已登录：写文章入口 -->
        <el-button v-if="isLogin" type="primary" size="default" round class="write-btn" @click="routerPostCreatePage">
          写文章
        </el-button>

        <!-- 未登录：登录按钮 -->
        <el-button v-if="!isLogin" type="primary" round class="login-btn" plain @click="routerLoginPage">
          登录
        </el-button>

        <!-- 已登录：头像 + 下拉菜单 -->
        <el-dropdown v-else @command="handleCommand">
          <el-avatar :size="34" class="user-avatar" :src="avatarUrl">{{ avatarText }}</el-avatar>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <span class="dd-item"><el-icon><User /></el-icon>我的主页</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="admin">
                <span class="dd-item"><el-icon><EditPen /></el-icon>写文章</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <span class="dd-item danger"><el-icon><SwitchButton /></el-icon>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { User, EditPen, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

// 登录状态：由全局 user store 的 token 决定
const userStore = useUserStore()
const isLogin = computed(() => !!userStore.token)
const avatarUrl = computed(() => userStore.userInfo?.avatar || '')
const avatarText = computed(() => (userStore.userInfo?.username ? userStore.userInfo.username.charAt(0).toUpperCase() : 'A'))

function routerHome() {
  router.push({ name: 'home' })
}

function routerLoginPage() {
  router.push({ name: 'login' })
}

function routerProfilePage() {
  router.push({ name: 'profile' })
}

function routerPostCreatePage() {
  router.push({ name: 'post-create' })
}

// 头像下拉菜单命令
function handleCommand(command: string) {
  if (command === 'profile') {
    routerProfilePage()
  } else if (command === 'admin') {
    routerPostCreatePage()
  } else if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push({ name: 'home' })
  }
}
</script>

<style scoped>
.home-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  border-bottom: 1px solid #e8ecf1;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 32px;
}

/* 品牌 */
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  cursor: pointer;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  font-size: 17px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(160deg, #14365c, #1d4e89);
}

.brand-name {
  font-size: 19px;
  font-weight: 700;
  color: #1f2d3d;
  letter-spacing: 0.3px;
}

/* 导航菜单 */
.nav-links {
  display: flex;
  align-items: center;
  gap: 28px;
  flex: 1;
}

.nav-link {
  position: relative;
  font-size: 15px;
  color: #5a6a7e;
  cursor: pointer;
  padding: 4px 0;
  transition: color 0.2s;
}

.nav-link:hover {
  color: #1d4e89;
}

.nav-link.active {
  color: #1d4e89;
  font-weight: 600;
}

.nav-link.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -6px;
  height: 3px;
  border-radius: 3px;
  background: #1d4e89;
}

/* 右侧操作区 */
.actions {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.user-avatar {
  cursor: pointer;
  background: #1d4e89;
  font-weight: 600;
}

.write-btn {
  font-weight: 600;
}

.dd-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dd-item .el-icon {
  font-size: 15px;
}

.dd-item.danger {
  color: #f56c6c;
}

/* 窄屏隐藏导航 */
@media (max-width: 768px) {
  .nav-links {
    display: none;
  }
}
</style>
