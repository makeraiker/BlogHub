<template>
  <nav class="profile-tabs" aria-label="个人主页内容">
    <button
      v-for="tab in tabs"
      :key="tab.key"
      class="tab-item"
      :class="{ active: tab.key === modelValue }"
      type="button"
      :aria-pressed="tab.key === modelValue"
      @click="modelValue = tab.key"
    >
      <span>{{ tab.label }}</span>
      <span class="count">{{ tab.count }}</span>
    </button>
  </nav>
</template>

<script setup lang="ts">
interface ProfileTab {
  key: string
  label: string
  count: number
}

defineProps<{ tabs: ProfileTab[] }>()
const modelValue = defineModel<string>({ default: 'articles' })
</script>

<style scoped>
.profile-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  overflow-x: auto;
}

.tab-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 48px;
  padding: 0 4px;
  color: var(--color-muted);
  background: transparent;
  font-size: 16px;
  font-weight: 500;
  white-space: nowrap;
  cursor: pointer;
}

.tab-item::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  background: var(--p-action);
  transform: scaleX(0);
  transition: transform 180ms var(--ease);
}

.tab-item:hover,
.tab-item.active {
  color: var(--p-action);
}

.tab-item.active::after {
  transform: scaleX(1);
}

.count {
  min-width: 26px;
  padding: 2px 8px;
  color: var(--color-muted);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 999px;
  font-size: 13px;
  line-height: 1.4;
  text-align: center;
}

.tab-item.active .count {
  color: var(--p-action-ink);
  background: var(--p-action);
  border-color: var(--p-action);
}
</style>
