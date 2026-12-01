<template>
  <nav class="profile-tabs">
    <button
      v-for="tab in tabs"
      :key="tab.key"
      class="tab-item"
      :class="{ active: tab.key === modelValue }"
      @click="modelValue = tab.key"
    >
      {{ tab.label }}
      <span class="count">{{ tab.count }}</span>
    </button>
  </nav>
</template>

<script setup lang="ts">
// 选项卡定义
interface ProfileTab {
  key: string
  label: string
  count: number
}

defineProps<{ tabs: ProfileTab[] }>()

// 当前选中选项卡，v-model 双向绑定到父组件
const modelValue = defineModel<string>({ default: 'articles' })
</script>

<style scoped>
.profile-tabs {
  display: flex;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  padding: 0 8px;
  margin-bottom: 20px;
  overflow-x: auto;
}

.tab-item {
  position: relative;
  border: none;
  background: none;
  padding: 16px 18px;
  font-size: 15px;
  color: #5a6a7e;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  transition: color 0.2s;
}

.tab-item:hover {
  color: #1d4e89;
}

/* 选中态：主题色 + 底部指示条 */
.tab-item.active {
  color: #1d4e89;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 0;
  height: 3px;
  border-radius: 3px 3px 0 0;
  background: #1d4e89;
}

/* 数量徽标 */
.count {
  font-size: 12px;
  line-height: 1;
  padding: 4px 8px;
  border-radius: 10px;
  color: #8492a6;
  background: #f0f2f5;
}

.tab-item.active .count {
  color: #fff;
  background: #1d4e89;
}
</style>
