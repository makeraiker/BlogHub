<template>
  <article class="post-card">
    <RouterLink class="post-card-link" :to="`/post/${post.id}`" :aria-label="`阅读文章：${post.title}`">
      <div class="cover">
        <img
          v-if="post.cover && !coverError"
          :src="post.cover"
          :alt="post.title"
          loading="lazy"
          @error="coverError = true"
        />
        <div v-else class="cover-fallback" aria-hidden="true">
          <span>{{ post.category?.charAt(0) || 'B' }}</span>
          <small>BlogHub</small>
        </div>
      </div>

      <div class="body">
        <div class="meta-top">
          <span class="category">{{ post.category }}</span>
          <time class="date" :datetime="post.date">{{ post.date }}</time>
        </div>

        <h3 class="title">{{ post.title }}</h3>
        <p class="excerpt">{{ post.excerpt }}</p>

        <div class="meta-bottom">
          <el-avatar :size="28" class="author-avatar">{{ post.author?.charAt(0) || 'B' }}</el-avatar>
          <span class="author">{{ post.author }}</span>
          <span class="stats">
            <span class="stat"><el-icon><View /></el-icon>{{ formatCount(post.views) }}</span>
            <span class="stat"><el-icon><ChatDotRound /></el-icon>{{ post.comments }}</span>
          </span>
        </div>

        <div class="card-footer">
          <div class="tags" aria-label="文章标签">
            <span v-for="tag in post.tags" :key="tag" class="tag"># {{ tag }}</span>
          </div>
          <span class="read-arrow" aria-hidden="true"><el-icon><ArrowRight /></el-icon></span>
        </div>
      </div>
    </RouterLink>
  </article>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ArrowRight, ChatDotRound, View } from '@element-plus/icons-vue'
import type { PostInfo } from '@/types/post'

defineProps<{ post: PostInfo }>()
const coverError = ref(false)

function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.post-card {
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  transition:
    transform 180ms var(--ease),
    border-color 180ms var(--ease),
    box-shadow 180ms var(--ease);
}

.post-card-link {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  min-height: 250px;
}

.cover {
  min-height: 100%;
  overflow: hidden;
  background: var(--p-inv-bg);
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 600ms var(--ease-enter);
}

.cover-fallback {
  height: 100%;
  min-height: 250px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 24px;
  color: var(--p-inv-ink);
  background: var(--p-inv-bg);
}

.cover-fallback span {
  font-size: 72px;
  line-height: 1;
  letter-spacing: -0.05em;
}

.cover-fallback small {
  color: var(--p-inv-muted);
  font-size: 13px;
}

.body {
  min-width: 0;
  display: flex;
  flex-direction: column;
  padding: 24px 28px;
}

.meta-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 13px;
}

.category {
  color: var(--p-action);
  font-weight: 500;
}

.date {
  color: var(--color-muted);
}

.title {
  display: -webkit-box;
  overflow: hidden;
  font-size: 22px;
  line-height: 1.4;
  transition: color 150ms var(--ease);
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.excerpt {
  display: -webkit-box;
  margin-top: 10px;
  overflow: hidden;
  color: var(--color-muted);
  font-size: 15px;
  line-height: 1.75;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.meta-bottom {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: auto;
  padding-top: 20px;
  color: var(--color-muted);
  font-size: 13px;
}

.author-avatar {
  color: var(--p-action-ink);
  background: var(--p-action);
  font-size: 12px;
}

.author {
  color: var(--p-ink);
}

.stats {
  display: inline-flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.stat {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  white-space: nowrap;
}

.card-footer {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
  color: var(--color-muted);
  font-size: 13px;
}

.read-arrow {
  flex-shrink: 0;
  color: var(--p-action);
  transition: transform 150ms var(--ease);
}

@media (hover: hover) and (pointer: fine) {
  .post-card:hover {
    border-color: var(--color-border-strong);
    box-shadow: var(--shadow-hover);
    transform: translateY(-2px);
  }

  .post-card:hover .cover img {
    transform: scale(1.03);
  }

  .post-card:hover .title {
    color: var(--p-action);
  }

  .post-card:hover .read-arrow {
    transform: translateX(3px);
  }
}

@media (max-width: 640px) {
  .post-card-link {
    grid-template-columns: 1fr;
  }

  .cover {
    aspect-ratio: 16 / 9;
  }

  .cover-fallback {
    min-height: 0;
    padding: 20px;
  }

  .cover-fallback span {
    font-size: 56px;
  }

  .body {
    padding: 20px;
  }

  .title {
    font-size: 20px;
  }

  .meta-bottom {
    flex-wrap: wrap;
  }

  .stats {
    gap: 12px;
  }
}

@media (max-width: 380px) {
  .stats {
    width: 100%;
    margin-left: 0;
  }
}
</style>
