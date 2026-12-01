<template>
  <!-- 仅登录且有用户信息时才展示当前用户卡片，未登录则不渲染 -->
  <div v-if="userInfo" class="side-card profile-card">
    <!-- 顶部渐变背景条 -->
    <div class="profile-bg" />

    <el-avatar :size="72" class="profile-avatar">
      <!-- 有头像则展示图片，否则回退到用户名首字母 -->
      <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="avatar" />
      <span v-else>{{ initial }}</span>
    </el-avatar>

    <h3 class="profile-name">{{ userInfo.username || 'Guest' }}</h3>

    <!-- 邮箱仅在存在时展示 -->
    <p v-if="userInfo.email" class="profile-email">{{ userInfo.email }}</p>

    <el-button type="primary" round class="profile-link" plain @click="goProfile">
      查看主页
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const { userInfo } = storeToRefs(useUserStore())

// 无头像时显示用户名首字母
const initial = computed(() => (userInfo.value?.username ? userInfo.value.username.charAt(0).toUpperCase() : 'G'))

function goProfile() {
  router.push('/profile')
}
</script>

<style scoped>
.side-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
}

.profile-card {
  text-align: center;
  padding-bottom: 24px;
  overflow: hidden;
}

/* 顶部背景条 */
.profile-bg {
  height: 64px;
  background: linear-gradient(160deg, #0b1f3a, #1d4e89);
}

/* 头像：压在背景条上 */
.profile-avatar {
  margin-top: -36px;
  border: 3px solid #fff;
  background: #f5f7fa;
  overflow: hidden;
}

.profile-name {
  margin: 10px 0 6px;
  font-size: 17px;
  font-weight: 700;
  color: #1f2d3d;
}

.profile-email {
  margin: 0 20px;
  font-size: 13px;
  line-height: 1.6;
  color: #8492a6;
  word-break: break-all;
}

.profile-link {
  margin-top: 18px;
  width: calc(100% - 40px);
  border-radius: 8px;
}
</style>
