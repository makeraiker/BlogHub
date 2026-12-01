<template>
  <nav class="category-nav">
    <el-tag
      v-for="cat in categories"
      :key="cat"
      :type="cat === modelValue ? 'primary' : 'info'"
      :effect="cat === modelValue ? 'dark' : 'plain'"
      size="large"
      class="cat-tag"
      @click="modelValue = cat"
    >
      {{ cat === 'All' ? '全部' : cat }}
    </el-tag>
  </nav>
</template>

<script setup lang="ts">
// 分类列表
defineProps<{ categories: string[] }>()

// 当前选中分类，v-model 双向绑定到父组件
const modelValue = defineModel<string>({ default: 'All' })
</script>

<style scoped>
.category-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
}

.cat-tag {
  cursor: pointer;
}
</style>
