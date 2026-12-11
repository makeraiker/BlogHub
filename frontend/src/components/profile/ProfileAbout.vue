<template>
  <section class="side-card about-card" aria-labelledby="about-title">
    <h2 id="about-title" class="side-title">关于作者</h2>

    <ul class="info-list">
      <li class="info-item"><span class="label">邮箱</span><span class="value">{{ user.email }}</span></li>
      <li class="info-item"><span class="label">所在地</span><span class="value">{{ user.location }}</span></li>
      <li class="info-item"><span class="label">加入时间</span><span class="value">{{ user.joinDate }}</span></li>
    </ul>

    <h3 class="sub-title">技能</h3>
    <div class="skills">
      <span v-for="skill in user.skills" :key="skill" class="skill">{{ skill }}</span>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { UserProfile } from '@/types/user'
defineProps<{ user: UserProfile }>()
</script>

<style scoped>
.side-card {
  padding: 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.side-title {
  font-size: 20px;
}

.info-list {
  margin-top: 12px;
  padding: 0;
  list-style: none;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  min-height: 48px;
  border-top: 1px solid var(--color-border);
  font-size: 13px;
}

.label {
  flex-shrink: 0;
  color: var(--color-muted);
}

.value {
  min-width: 0;
  overflow: hidden;
  text-align: right;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sub-title {
  margin-top: 24px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 0;
}

.skills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.skill {
  padding: 4px 10px;
  color: var(--color-muted);
  background: var(--color-surface-soft);
  border: 1px solid var(--color-border);
  border-radius: 999px;
  font-size: 13px;
}
</style>
