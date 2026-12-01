<template>
  <section class="profile-card">
    <!-- 封面背景 -->
    <div class="cover">
      <img :src="user.cover" alt="cover" />
    </div>

    <div class="header-body">
      <!-- 左：头像 + 基本信息 -->
      <div class="identity">
        <!-- 头像：悬停出现遮罩，点击打开上传弹窗 -->
        <div class="avatar-wrap" @click="showUploader = true">
          <el-avatar :size="96" class="avatar">
            <img :src="avatarUrl" alt="avatar" />
          </el-avatar>
          <span class="avatar-mask">更换头像</span>
        </div>

        <div class="info">
          <h2 class="name">{{ user.username }}</h2>
          <p class="bio">{{ user.bio }}</p>
          <p class="meta">
            <span>{{ user.location }}</span>
            <span class="dot">·</span>
            <span>加入于 {{ user.joinDate }}</span>
          </p>
        </div>
      </div>
    </div>

    <!-- 数据统计 -->
    <div class="stats">
      <div class="stat-item">
        <strong>{{ formatCount(user.posts) }}</strong>
        <span>文章</span>
      </div>
      <div class="stat-item">
        <strong>{{ formatCount(user.followers) }}</strong>
        <span>关注者</span>
      </div>
      <div class="stat-item">
        <strong>{{ formatCount(user.following) }}</strong>
        <span>关注</span>
      </div>
      <div class="stat-item">
        <strong>{{ formatCount(user.likes) }}</strong>
        <span>获赞</span>
      </div>
    </div>

    <!-- 头像上传弹窗 -->
    <AvatarUploader v-model="showUploader" :current-avatar="avatarUrl" @uploaded="onUploaded" />
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { UserProfile } from '@/types/user'
import AvatarUploader from '@/components/profile/AvatarUploader.vue'

const props = defineProps<{ user: UserProfile }>()

// 展示用的头像地址：初始取自用户信息，上传成功后本地替换
// TODO: 后端就绪后改为由接口/store 统一驱动
const avatarUrl = ref(props.user.avatar)

// 上传弹窗显示状态
const showUploader = ref(false)

// 上传成功：更新本地展示头像
function onUploaded(url: string) {
  avatarUrl.value = url
  ElMessage.success('头像已更新。')
}

// 数字格式化：1234 -> 1.2k
function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.profile-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  overflow: hidden;
}

/* 封面 */
.cover {
  height: 180px;
  background: linear-gradient(160deg, #0b1f3a, #1d4e89);
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 头像压在封面上 */
.identity {
  display: flex;
  align-items: flex-end;
  gap: 20px;
  margin-top: -40px;
  padding: 0 24px;
}

.avatar {
  border: 4px solid #fff;
  background: #f5f7fa;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(15, 42, 67, 0.15);
}

/* 头像容器：悬停显示更换遮罩 */
.avatar-wrap {
  position: relative;
  flex-shrink: 0;
  cursor: pointer;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: rgba(11, 31, 58, 0.55);
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-wrap:hover .avatar-mask {
  opacity: 1;
}

.info {
  padding-bottom: 4px;
  min-width: 0;
}

.name {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
}

.bio {
  margin: 0 0 6px;
  font-size: 14px;
  line-height: 1.6;
  color: #5a6a7e;
}

.meta {
  margin: 0;
  font-size: 13px;
  color: #8492a6;
  display: flex;
  align-items: center;
  gap: 8px;
}

.dot {
  color: #c0c8d2;
}

/* 信息行与操作按钮：一行排布 */
.header-body {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-top: 0;
}

/* 四列统计 */
.stats {
  display: flex;
  margin: 20px 24px 0;
  padding: 16px 0;
  border-top: 1px solid #f0f2f5;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-item strong {
  font-size: 17px;
  color: #1f2d3d;
}

.stat-item span {
  font-size: 12px;
  color: #8492a6;
}

/* 窄屏适配 */
@media (max-width: 640px) {
  .header-body {
    flex-direction: column;
  }

  .identity {
    flex-direction: column;
    align-items: flex-start;
    margin-top: -56px;
  }

  .stats {
    margin: 16px 24px 0;
  }
}
</style>
