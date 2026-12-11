<template>
  <section class="profile-card" :aria-label="`${user.username}的个人主页`">
    <div class="cover">
      <img v-if="user.cover && !coverError" :src="user.cover" :alt="`${user.username}的主页封面`" @error="coverError = true" />
      <span v-else aria-hidden="true">BlogHub</span>
    </div>

    <div class="header-body">
      <div class="identity">
        <button class="avatar-wrap" type="button" aria-label="更换头像" @click="showUploader = true">
          <el-avatar :size="104" class="avatar">
            <img v-if="avatarUrl && !avatarError" :src="avatarUrl" :alt="`${user.username}的头像`" @error="avatarError = true" />
            <span v-else>{{ user.username?.charAt(0).toUpperCase() || 'B' }}</span>
          </el-avatar>
          <span class="avatar-mask">更换头像</span>
        </button>

        <div class="info">
          <h1 class="name">{{ user.username }}</h1>
          <p class="bio">{{ user.bio }}</p>
          <p class="meta">
            <span>{{ user.location }}</span>
            <span class="dot" aria-hidden="true">·</span>
            <span>加入于 {{ user.joinDate }}</span>
          </p>
        </div>
      </div>
    </div>

    <div class="stats" aria-label="账号数据">
      <div class="stat-item"><strong>{{ formatCount(user.posts) }}</strong><span>文章</span></div>
      <div class="stat-item"><strong>{{ formatCount(user.followers) }}</strong><span>关注者</span></div>
      <div class="stat-item"><strong>{{ formatCount(user.following) }}</strong><span>关注</span></div>
      <div class="stat-item"><strong>{{ formatCount(user.likes) }}</strong><span>获赞</span></div>
    </div>

    <AvatarUploader v-model="showUploader" :current-avatar="avatarUrl" @uploaded="onUploaded" />
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { UserProfile } from '@/types/user'
import AvatarUploader from '@/components/profile/AvatarUploader.vue'

const props = defineProps<{ user: UserProfile }>()
const avatarUrl = ref(props.user.avatar)
const avatarError = ref(false)
const coverError = ref(false)
const showUploader = ref(false)

function onUploaded(url: string) {
  avatarUrl.value = url
  avatarError.value = false
  ElMessage.success('头像已更新。')
}

function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.profile-card {
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.cover {
  height: 200px;
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  padding: 24px;
  overflow: hidden;
  color: rgba(223, 222, 219, 0.2);
  background: var(--p-inv-bg);
  font-family: var(--font-display);
  font-size: clamp(48px, 8vw, 104px);
  line-height: 0.9;
  letter-spacing: -0.06em;
}

.cover img {
  width: 100%;
  height: 100%;
  margin: -24px;
  object-fit: cover;
}

.identity {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  margin-top: -48px;
  padding-inline: 32px;
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
  padding: 0;
  background: transparent;
  border-radius: 50%;
  cursor: pointer;
}

.avatar {
  border: 4px solid var(--color-surface);
  color: var(--p-action-ink);
  background: var(--p-action);
  font-size: 32px;
  box-shadow: 0 4px 16px rgba(38, 37, 30, 0.14);
}

.avatar-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: rgba(38, 37, 30, 0.64);
  border-radius: 50%;
  font-size: 13px;
  opacity: 0;
  transition: opacity 150ms var(--ease);
}

.avatar-wrap:hover .avatar-mask,
.avatar-wrap:focus-visible .avatar-mask {
  opacity: 1;
}

.info {
  min-width: 0;
  padding-bottom: 4px;
}

.name {
  overflow-wrap: anywhere;
  font-size: 30px;
  line-height: 1.25;
}

.bio {
  margin-top: 6px;
  color: var(--color-muted);
  font-size: 15px;
}

.meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
  color: var(--color-muted);
  font-size: 13px;
}

.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin: 28px 32px 0;
  padding-block: 24px;
  border-top: 1px solid var(--color-border);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-item strong {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 400;
  font-variant-numeric: tabular-nums;
}

.stat-item span {
  color: var(--color-muted);
  font-size: 13px;
}

@media (max-width: 639px) {
  .cover {
    height: 160px;
  }

  .identity {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    margin-top: -52px;
    padding-inline: 20px;
  }

  .info {
    padding-bottom: 0;
  }

  .name {
    font-size: 26px;
  }

  .stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 24px 0;
    margin: 24px 20px 0;
  }
}
</style>
