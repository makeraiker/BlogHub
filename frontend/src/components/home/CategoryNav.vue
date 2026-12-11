<template>
  <nav class="category-nav" aria-label="按分类筛选文章">
    <button
      v-for="cat in categories"
      :key="cat"
      class="cat-button"
      :class="{ active: cat === modelValue }"
      type="button"
      :aria-pressed="cat === modelValue"
      @click="modelValue = cat"
    >
      <span>{{ cat === 'All' ? '全部' : cat }}</span>
    </button>
  </nav>
</template>

<script setup lang="ts">
defineProps<{ categories: string[] }>()
const modelValue = defineModel<string>({ default: 'All' })
</script>

<style scoped>
.category-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 32px;
}

.cat-button {
  min-height: 44px;
  padding: 0 18px;
  color: var(--color-muted);
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition:
    color 150ms var(--ease),
    background-color 150ms var(--ease),
    border-color 150ms var(--ease),
    transform 150ms var(--ease);
}

.cat-button:hover {
  color: var(--p-ink);
  background: var(--color-surface);
  border-color: var(--color-border-strong);
}

.cat-button.active {
  color: var(--p-action-ink);
  background: var(--p-action);
  border-color: var(--p-action);
}

.cat-button:active {
  transform: scale(0.985);
}
</style>
