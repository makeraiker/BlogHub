<template>
  <section class="hero">
    <div class="hero-inner">
      <h1 class="hero-title">分享值得传播的想法</h1>
      <p class="hero-subtitle">
        关于软件开发的文章、教程与见解，尽在 BlogHub。
      </p>

      <!-- 站内搜索：输入即过滤 -->
      <div class="hero-search">
        <el-input
          v-model="keyword"
          size="large"
          placeholder="搜索文章标题..."
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { Search } from '@element-plus/icons-vue'
// v-model 双向绑定搜索关键词（Vue 3.4+ 的 defineModel）
const keyword = defineModel<string>({ default: '' })
</script>

<style scoped>
.hero {
  background: linear-gradient(160deg, #0b1f3a 0%, #14365c 55%, #1d4e89 100%);
  color: #fff;
}

.hero-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;
  text-align: center;
}

.hero-title {
  margin: 0 0 12px;
  font-size: 44px;
  font-weight: 700;
  line-height: 1.2;
}

.hero-subtitle {
  margin: 0 0 32px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.75);
}

/* 搜索框 */
.hero-search {
  max-width: 520px;
  margin: 0 auto;
}

.hero-search :deep(.el-input__wrapper) {
  border-radius: 24px;
  padding: 4px 18px;
  box-shadow: 0 8px 24px rgba(11, 31, 58, 0.25);
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 32px;
  }
}
</style>
