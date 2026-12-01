<template>
  <div class="side-card about-card">
    <h3 class="side-title">关于</h3>

    <!-- 基本信息行 -->
    <ul class="info-list">
      <li class="info-item">
        <span class="label">邮箱</span>
        <span class="value">{{ user.email }}</span>
      </li>
      <li class="info-item">
        <span class="label">所在地</span>
        <span class="value">{{ user.location }}</span>
      </li>
      <li class="info-item">
        <span class="label">加入时间</span>
        <span class="value">{{ user.joinDate }}</span>
      </li>
    </ul>

    <!-- 技能标签 -->
    <h4 class="sub-title">技能</h4>
    <div class="skills">
      <el-tag v-for="skill in user.skills" :key="skill" size="small" type="info" effect="plain">
        {{ skill }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { UserProfile } from '@/types/user'

defineProps<{ user: UserProfile }>()
</script>

<style scoped>
.side-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  padding: 20px;
}

.side-title {
  margin: 0 0 14px;
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
}

.info-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid #f0f2f5;
  font-size: 13px;
}

.info-item:first-child {
  border-top: none;
  padding-top: 0;
}

.label {
  color: #8492a6;
  flex-shrink: 0;
}

.value {
  color: #1f2d3d;
  text-align: right;
  /* 超出省略 */
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sub-title {
  margin: 16px 0 10px;
  font-size: 13px;
  font-weight: 600;
  color: #5a6a7e;
}

.skills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
