<template>
  <section v-if="userInfo" class="side-card profile-card" aria-labelledby="side-profile-title">
    <p class="profile-label">当前账号</p>
    <div class="profile-identity">
      <el-avatar :size="56" class="profile-avatar">
        <img v-if="userInfo.avatar" :src="userInfo.avatar" :alt="`${userInfo.username}的头像`" />
        <span v-else>{{ initial }}</span>
      </el-avatar>
      <div>
        <h3 id="side-profile-title" class="profile-name">{{ userInfo.username || 'Guest' }}</h3>
        <p class="profile-role">BlogHub 作者</p>
      </div>
    </div>

    <p v-if="userInfo.email" class="profile-email">{{ userInfo.email }}</p>
    <el-button class="profile-link" @click="goProfile">
      查看个人主页
      <el-icon><ArrowRight /></el-icon>
    </el-button>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const { userInfo } = storeToRefs(useUserStore())
const initial = computed(() => (userInfo.value?.username ? userInfo.value.username.charAt(0).toUpperCase() : 'G'))

function goProfile() {
  router.push('/profile')
}
</script>

<style scoped>
.side-card {
  padding: 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.profile-label {
  margin-bottom: 16px;
  color: var(--color-muted);
  font-size: 13px;
}

.profile-identity {
  display: flex;
  align-items: center;
  gap: 14px;
}

.profile-avatar {
  color: var(--p-action-ink);
  background: var(--p-action);
  font-size: 20px;
}

.profile-name {
  overflow-wrap: anywhere;
  font-size: 19px;
}

.profile-role {
  margin-top: 2px;
  color: var(--color-muted);
  font-size: 13px;
}

.profile-email {
  margin-top: 16px;
  overflow-wrap: anywhere;
  color: var(--color-muted);
  font-size: 13px;
}

.profile-link {
  width: 100%;
  justify-content: space-between;
  margin-top: 20px;
}
</style>
