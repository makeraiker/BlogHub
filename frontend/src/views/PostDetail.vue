<template>
  <div class="post-detail-page">
    <HomeHeader />

    <main id="main-content" class="detail-main content-wrap wrap">
      <RouterLink class="back-link" :to="{ name: 'home', hash: '#articles' }">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回文章列表</span>
      </RouterLink>

      <article v-if="loading" class="detail-article detail-loading" role="status">
        <span class="sr-only">正在加载文章</span>
        <div class="loading-cover" aria-hidden="true" />
        <div class="detail-body" aria-hidden="true">
          <span class="loading-line short" />
          <span class="loading-line title" />
          <span class="loading-line medium" />
          <span class="loading-line" />
          <span class="loading-line" />
        </div>
      </article>

      <el-result
        v-else-if="loadError || !post"
        icon="error"
        title="文章暂时没有打开"
        :sub-title="loadError || '文章不存在、已删除，或暂时无法访问。'"
      >
        <template #extra>
          <div class="result-actions">
            <el-button @click="loadPost">重新加载</el-button>
            <el-button type="primary" @click="router.push('/home')">返回首页</el-button>
          </div>
        </template>
      </el-result>

      <article v-else class="detail-article">
        <div v-if="post.cover && !coverError" class="detail-cover">
          <img :src="post.cover" :alt="post.title" @error="coverError = true" />
        </div>

        <div class="detail-body">
          <header class="detail-header">
            <span class="detail-category">{{ post.category }}</span>
            <h1 class="detail-title">{{ post.title }}</h1>

            <div class="detail-meta">
              <el-avatar :size="36" class="detail-author-avatar">{{ post.author?.charAt(0) || 'B' }}</el-avatar>
              <span class="detail-author">{{ post.author }}</span>
              <span class="meta-divider" aria-hidden="true" />
              <span class="detail-views"><el-icon><View /></el-icon>{{ formatCount(post.views) }} 次阅读</span>
              <time class="detail-date" :datetime="post.date">{{ post.date }}</time>
            </div>

            <p v-if="post.excerpt" class="detail-excerpt">{{ post.excerpt }}</p>
          </header>

          <div class="detail-content">
            <MdPreview :model-value="post.content" :editor-id="previewId" />
          </div>

          <footer v-if="post.tags.length" class="detail-tags" aria-label="文章标签">
            <span v-for="tag in post.tags" :key="tag" class="detail-tag"># {{ tag }}</span>
          </footer>
        </div>
      </article>
    </main>

    <HomeFooter />
    <el-backtop :right="24" :bottom="24" />
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MdPreview } from 'md-editor-v3'
import { ArrowLeft, View } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import type { PostDetail } from '@/types/post'
import { getPostDetail } from '@/api/post'
import HomeHeader from '@/components/home/HomeHeader.vue'
import HomeFooter from '@/components/home/HomeFooter.vue'

const route = useRoute()
const router = useRouter()
const post = ref<PostDetail | null>(null)
const loading = ref(true)
const loadError = ref('')
const coverError = ref(false)
const previewId = 'post-preview'

async function loadPost() {
  const id = Number(route.params.id)
  if (!id) {
    loading.value = false
    loadError.value = '文章地址无效，请返回文章列表重新选择。'
    return
  }

  loading.value = true
  loadError.value = ''
  coverError.value = false
  try {
    const res = await getPostDetail(id)
    if (res.statusCode === 200 && res.data) {
      post.value = res.data
      document.title = `${res.data.title}｜BlogHub`
    } else {
      post.value = null
      loadError.value = res.message || '文章不存在或暂时无法访问。'
    }
  } catch (error) {
    post.value = null
    loadError.value = error instanceof Error ? '网络连接异常，请稍后重试。' : '文章加载失败，请稍后重试。'
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, loadPost, { immediate: true })

onBeforeUnmount(() => {
  document.title = 'BlogHub｜软件开发与技术写作博客'
})

function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
}

.detail-main {
  padding-block: 40px 96px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-height: 44px;
  margin-bottom: 24px;
  color: var(--color-muted);
  font-size: 14px;
  font-weight: 500;
  transition: color 150ms var(--ease);
}

.back-link .el-icon {
  transition: transform 150ms var(--ease);
}

.back-link:hover {
  color: var(--p-action);
}

.back-link:hover .el-icon {
  transform: translateX(-3px);
}

.detail-article {
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.detail-cover {
  aspect-ratio: 16 / 7;
  max-height: 460px;
  overflow: hidden;
  background: var(--p-inv-bg);
}

.detail-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-body {
  width: min(100%, 880px);
  margin-inline: auto;
  padding: 56px 48px 64px;
}

.detail-category {
  color: var(--p-action);
  font-size: 14px;
  font-weight: 500;
}

.detail-title {
  margin-top: 16px;
  font-size: clamp(34px, 4.2vw, 48px);
  line-height: 1.22;
  overflow-wrap: anywhere;
}

.detail-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px 14px;
  margin-top: 24px;
  color: var(--color-muted);
  font-size: 14px;
}

.detail-author-avatar {
  color: var(--p-action-ink);
  background: var(--p-action);
}

.detail-author {
  color: var(--p-ink);
  font-weight: 500;
}

.meta-divider {
  width: 1px;
  height: 16px;
  background: var(--color-border);
}

.detail-views {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.detail-date {
  margin-left: auto;
}

.detail-excerpt {
  margin-top: 32px;
  padding: 24px;
  color: var(--color-muted);
  background: var(--color-surface-soft);
  border-radius: var(--radius-md);
  font-size: 18px;
  line-height: 1.8;
}

.detail-content {
  margin-top: 40px;
  padding-top: 40px;
  border-top: 1px solid var(--color-border);
}

.detail-content :deep(.md-editor-preview-wrapper) {
  padding: 0;
}

.detail-content :deep(.md-editor-preview) {
  color: var(--p-ink);
  font-family: var(--font-text);
  font-size: 17px;
  line-height: 1.9;
}

.detail-content :deep(.md-editor-preview h2) {
  margin-top: 48px;
  font-size: 30px;
  font-weight: 500;
  line-height: 1.35;
}

.detail-content :deep(.md-editor-preview h3) {
  margin-top: 36px;
  font-size: 23px;
  font-weight: 500;
}

.detail-content :deep(.md-editor-preview a) {
  color: var(--p-action);
  text-decoration: underline;
  text-underline-offset: 3px;
}

.detail-content :deep(.md-editor-preview img) {
  border-radius: var(--radius-md);
}

.detail-content :deep(.md-editor-preview blockquote) {
  margin-inline: 0;
  padding: 16px 20px;
  color: var(--color-muted);
  background: var(--color-surface-soft);
  border-left: 3px solid var(--p-action);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
}

.detail-content :deep(.md-editor-preview pre) {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.detail-content :deep(.md-editor-preview table) {
  font-size: 15px;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 16px;
  margin-top: 48px;
  padding-top: 24px;
  color: var(--color-muted);
  border-top: 1px solid var(--color-border);
  font-size: 14px;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.loading-cover,
.loading-line {
  background: var(--p-surface);
  animation: detail-pulse 1.6s ease-in-out infinite alternate;
}

.loading-cover {
  height: 360px;
}

.loading-line {
  width: 100%;
  height: 16px;
  margin-bottom: 20px;
  border-radius: 4px;
}

.loading-line.short { width: 20%; }
.loading-line.medium { width: 65%; }
.loading-line.title { width: 86%; height: 48px; margin-block: 16px 32px; }

@keyframes detail-pulse {
  from { opacity: 0.48; }
  to { opacity: 1; }
}

@media (max-width: 639px) {
  .detail-main {
    padding-block: 24px 64px;
  }

  .detail-cover {
    aspect-ratio: 16 / 10;
  }

  .detail-body {
    padding: 32px 20px 40px;
  }

  .detail-title {
    font-size: 32px;
  }

  .detail-date {
    width: 100%;
    margin-left: 0;
  }

  .meta-divider {
    display: none;
  }

  .detail-excerpt {
    padding: 20px;
    font-size: 16px;
  }

  .detail-content {
    margin-top: 32px;
    padding-top: 32px;
  }

  .detail-content :deep(.md-editor-preview) {
    font-size: 16px;
  }

  .loading-cover {
    height: 220px;
  }

  .result-actions {
    flex-direction: column;
  }
}

@media (prefers-reduced-motion: reduce) {
  .loading-cover,
  .loading-line {
    animation: none;
  }
}
</style>
