<template>
  <section class="hero" data-enter aria-labelledby="hero-title">
    <div class="hero-inner content-wrap wrap">
      <div class="hero-copy">
        <p class="hero-kicker">
          <span>开发者的技术博客</span>
          <span aria-hidden="true">·</span>
          <span>{{ postCount }} 篇文章</span>
        </p>
        <h1 id="hero-title" class="hero-title">软件开发与<br />技术写作博客</h1>
        <p class="hero-subtitle">
          记录前端、后端与数据库实践。找到一篇值得读完的文章，也写下自己的经验与思考。
        </p>

        <label class="search-label" for="post-search">搜索文章</label>
        <form class="hero-search" role="search" @submit.prevent="emit('search')">
          <el-input
            id="post-search"
            v-model="keyword"
            size="large"
            placeholder="搜索标题、摘要或标签"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" native-type="submit" class="search-button">
            查找文章
            <el-icon class="button-arrow"><ArrowRight /></el-icon>
          </el-button>
        </form>
      </div>

      <RouterLink
        v-if="featuredPost"
        class="featured-card"
        data-visual
        :to="`/post/${featuredPost.id}`"
        :aria-label="`阅读文章：${featuredPost.title}`"
      >
        <div class="featured-cover">
          <img v-if="featuredPost.cover" :src="featuredPost.cover" :alt="featuredPost.title" />
          <div v-else class="cover-fallback" aria-hidden="true">B</div>
          <span class="featured-label">本期精选</span>
        </div>
        <div class="featured-content">
          <div class="featured-meta">
            <span>{{ featuredPost.category }}</span>
            <time :datetime="featuredPost.date">{{ featuredPost.date }}</time>
          </div>
          <p class="featured-title">{{ featuredPost.title }}</p>
          <span class="read-action">
            阅读这篇文章
            <el-icon><ArrowRight /></el-icon>
          </span>
        </div>
      </RouterLink>

      <div v-else class="featured-card feature-placeholder" data-visual aria-label="BlogHub 技术写作">
        <div class="placeholder-visual" aria-hidden="true">
          <svg class="placeholder-mark" viewBox="0 0 100 100" role="img" aria-label="BlogHub 标识">
            <circle cx="50" cy="50" r="43" fill="none" stroke="currentColor" stroke-width="2" />
            <path d="M28 61a27 27 0 1 1 43 8" fill="none" stroke="currentColor" stroke-width="5" stroke-linecap="round" />
          </svg>
          <span class="placeholder-line line-one" />
          <span class="placeholder-line line-two" />
          <span class="placeholder-line line-three" />
        </div>
        <div class="featured-content">
          <div class="featured-meta"><span>BlogHub</span><span>Engineering notes</span></div>
          <p class="featured-title">{{ loading ? '正在整理最新文章' : '技术经验，值得被认真记录' }}</p>
          <span class="read-action">从搜索开始阅读<el-icon><ArrowRight /></el-icon></span>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ArrowRight, Search } from '@element-plus/icons-vue'
import type { PostInfo } from '@/types/post'

withDefaults(
  defineProps<{
    featuredPost?: PostInfo | null
    postCount?: number
    loading?: boolean
  }>(),
  {
    featuredPost: null,
    postCount: 0,
    loading: false,
  },
)

const keyword = defineModel<string>({ default: '' })
const emit = defineEmits<{ search: [] }>()
</script>

<style scoped>
.hero {
  min-height: calc(100svh - var(--nav-height));
  display: flex;
  align-items: center;
  overflow: hidden;
}

.hero-inner {
  display: grid;
  grid-template-columns: minmax(0, 5fr) minmax(0, 6fr);
  gap: 64px;
  align-items: center;
  padding-block: 64px;
}

.hero-copy {
  min-width: 0;
}

.hero-kicker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
  color: var(--color-muted);
  font-size: 14px;
  font-weight: 500;
}

.hero-title {
  font-size: clamp(48px, 5vw, 76px);
  line-height: 1.04;
  letter-spacing: var(--display-tracking-xl);
}

.hero-subtitle {
  max-width: 38em;
  margin-top: 24px;
  color: var(--color-muted);
  font-size: 18px;
  line-height: 1.75;
}

.search-label {
  display: block;
  margin-top: 32px;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
}

.hero-search {
  display: flex;
  gap: 12px;
  margin-top: 0;
}

.hero-search :deep(.el-input) {
  flex: 1;
}

.hero-search :deep(.el-input__wrapper) {
  min-height: 52px;
  padding-inline: 16px;
}

.search-button {
  min-height: 52px;
  flex-shrink: 0;
}

.button-arrow,
.read-action .el-icon {
  transition: transform 150ms var(--ease);
}

.search-button:hover .button-arrow,
.featured-card:hover .read-action .el-icon {
  transform: translateX(3px);
}

.featured-card {
  min-width: 0;
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  transition:
    transform 180ms var(--ease),
    border-color 180ms var(--ease),
    box-shadow 180ms var(--ease);
}

.featured-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: var(--p-inv-bg);
}

.featured-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 600ms var(--ease-enter);
}

.cover-fallback {
  height: 100%;
  display: grid;
  place-items: center;
  color: rgba(255, 255, 255, 0.16);
  background: var(--p-inv-bg);
  font-family: var(--font-display);
  font-size: 180px;
  line-height: 1;
}

.featured-label {
  position: absolute;
  top: 20px;
  left: 20px;
  padding: 6px 12px;
  color: var(--p-ink);
  background: var(--color-surface);
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
}

.featured-content {
  padding: 24px 28px 28px;
}

.featured-meta {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  color: var(--color-muted);
  font-size: 13px;
}

.featured-meta span:first-child {
  color: var(--p-action);
  font-weight: 500;
}

.featured-title {
  display: -webkit-box;
  margin-top: 12px;
  overflow: hidden;
  font-size: 26px;
  line-height: 1.35;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.read-action {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 20px;
  color: var(--p-action);
  font-size: 15px;
  font-weight: 500;
}

.feature-placeholder {
  cursor: default;
}

.placeholder-visual {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  color: var(--p-inv-ink);
  background: var(--p-inv-bg);
}

.placeholder-mark {
  position: absolute;
  top: 32px;
  left: 32px;
  width: 112px;
  height: 112px;
}

.placeholder-line {
  position: absolute;
  right: 32px;
  left: 45%;
  height: 1px;
  background: rgba(223, 222, 219, 0.32);
}

.line-one { top: 42%; }
.line-two { top: 56%; }
.line-three { top: 70%; right: 18%; }

.hero-copy > * {
  animation: hero-rise 650ms var(--ease-enter) both;
}

.hero-copy > :nth-child(2) { animation-delay: 80ms; }
.hero-copy > :nth-child(3) { animation-delay: 140ms; }
.hero-copy > :nth-child(4) { animation-delay: 200ms; }

.featured-card {
  animation: feature-settle 900ms var(--ease-enter) both;
}

@keyframes hero-rise {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes feature-settle {
  from { opacity: 0; transform: scale(0.98); }
  to { opacity: 1; transform: scale(1); }
}

@media (hover: hover) and (pointer: fine) {
  a.featured-card:hover {
    border-color: var(--color-border-strong);
    box-shadow: var(--shadow-hover);
    transform: translateY(-2px);
  }

  a.featured-card:hover .featured-cover img {
    transform: scale(1.03);
  }
}

@media (max-width: 1100px) {
  .hero-inner {
    gap: 40px;
  }

  .hero-title {
    font-size: clamp(44px, 5.5vw, 62px);
  }

  .hero-search {
    flex-direction: column;
  }

  .search-button {
    align-self: flex-start;
  }
}

@media (max-width: 820px) {
  .hero-inner {
    grid-template-columns: 1fr;
    gap: 40px;
    padding-block: 48px;
  }

  .hero-copy {
    max-width: 640px;
  }

  .hero-search {
    max-width: 560px;
    flex-direction: row;
  }

  .featured-card {
    display: grid;
    grid-template-columns: minmax(220px, 0.9fr) 1.1fr;
  }

  .featured-cover,
  .placeholder-visual {
    height: 100%;
    aspect-ratio: auto;
  }

  .featured-content {
    align-self: center;
  }
}

@media (max-width: 639px) {
  .hero {
    align-items: flex-start;
  }

  .hero-inner {
    gap: 32px;
    padding-block: 40px 32px;
  }

  .hero-kicker {
    margin-bottom: 16px;
  }

  .hero-title {
    font-size: 42px;
    line-height: 1.08;
  }

  .hero-subtitle {
    margin-top: 20px;
    font-size: 16px;
  }

  .search-label {
    margin-top: 24px;
  }

  .hero-search {
    flex-direction: column;
    margin-top: 0;
  }

  .search-button {
    width: 100%;
  }

  .featured-card {
    display: block;
  }

  .featured-cover,
  .placeholder-visual {
    height: auto;
    aspect-ratio: 2 / 1;
  }

  .featured-content {
    padding: 16px 20px 20px;
  }

  .featured-title {
    font-size: 20px;
  }

  .read-action {
    margin-top: 12px;
  }

  .featured-label {
    top: 12px;
    left: 12px;
  }

  .placeholder-mark {
    top: 20px;
    left: 20px;
    width: 80px;
    height: 80px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .hero-copy > *,
  .featured-card {
    animation: none;
  }
}
</style>
