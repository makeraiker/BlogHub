<template>
  <div class="post-detail-page">
    <!-- 顶部导航栏 -->
    <HomeHeader />

    <main class="detail-main">
      <!-- 加载失败提示 -->
      <el-result
        v-if="!post"
        icon="error"
        title="文章不存在或已删除"
      >
        <template #extra>
          <el-button type="primary" @click="router.push('/home')">返回首页</el-button>
        </template>
      </el-result>

      <template v-else>
        <!-- 文章主体 -->
        <article class="detail-article">
          <!-- 封面 -->
          <div v-if="post.cover" class="detail-cover">
            <img :src="post.cover" :alt="post.title" />
          </div>

          <!-- 标题与元信息 -->
          <div class="detail-header">
            <el-tag size="small" effect="dark" type="primary">{{ post.category }}</el-tag>
            <h1 class="detail-title">{{ post.title }}</h1>

            <div class="detail-meta">
              <el-avatar :size="28" class="detail-author-avatar">
                {{ post.author.charAt(0) }}
              </el-avatar>
              <span class="detail-author">{{ post.author }}</span>
              <el-icon class="meta-icon"><View /></el-icon>
              <span class="detail-views">{{ formatCount(post.views) }} 阅读</span>
              <span class="detail-date">{{ post.date }}</span>
            </div>

            <p v-if="post.excerpt" class="detail-excerpt">{{ post.excerpt }}</p>
          </div>

          <!-- Markdown 正文渲染 -->
          <div class="detail-content">
            <MdPreview
              :model-value="post.content"
              :editor-id="previewId"
            />
          </div>

          <!-- 标签 -->
          <div v-if="post.tags.length" class="detail-tags">
            <el-tag
              v-for="tag in post.tags"
              :key="tag"
              size="small"
              type="info"
              effect="plain"
            >
              {{ tag }}
            </el-tag>
          </div>
        </article>
      </template>
    </main>

    <!-- 返回顶部 -->
    <el-backtop :right="40" :bottom="40" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MdPreview } from 'md-editor-v3'
import { View } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import type { PostDetail } from '@/types/post'
import { getPostDetail } from '@/api/post'
import HomeHeader from '@/components/home/HomeHeader.vue'

const route = useRoute()
const router = useRouter()

const post = ref<PostDetail | null>(null)
// 预览组件需要一个唯一 id
const previewId = 'post-preview'

onMounted(async () => {
  const id = Number(route.params.id)
  if (!id) return

  const res = await getPostDetail(id)
  if (res.statusCode === 200 && res.data) {
    post.value = res.data
  }
})

// 数字格式化：1234 -> 1.2k
function formatCount(n: number): string {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n)
}
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.detail-main {
  max-width: 860px;
  margin: 0 auto;
  padding: 32px 24px 60px;
}

/* 文章主体卡片 */
.detail-article {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 67, 0.06);
  overflow: hidden;
  padding: 0 48px 48px;
}

.detail-cover {
  margin: 0 -48px 0;
}

.detail-cover img {
  width: 100%;
  max-height: 380px;
  object-fit: cover;
  display: block;
}

.detail-header {
  padding-top: 28px;
}

.detail-title {
  margin: 12px 0 14px;
  font-size: 30px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1.3;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #8492a6;
}

.detail-author-avatar {
  background: #1d4e89;
  font-size: 12px;
}

.detail-author {
  color: #4a5a6e;
}

.detail-views {
  color: #8492a6;
}

.meta-icon {
  color: #8492a6;
}

.detail-date {
  margin-left: auto;
}

.detail-excerpt {
  margin: 16px 0 0;
  padding: 14px 18px;
  font-size: 14px;
  line-height: 1.8;
  color: #5a6a7e;
  background: #f5f7fa;
  border-left: 3px solid #1d4e89;
  border-radius: 6px;
}

/* Markdown 正文 */
.detail-content {
  margin-top: 28px;
  border-top: 1px solid #f0f2f5;
  padding-top: 28px;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px solid #f0f2f5;
}

/* 窄屏：缩小留白 */
@media (max-width: 640px) {
  .detail-article {
    padding: 0 20px 32px;
  }

  .detail-cover {
    margin: 0 -20px 0;
  }

  .detail-title {
    font-size: 24px;
  }
}
</style>