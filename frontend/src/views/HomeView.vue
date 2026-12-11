<template>
  <div class="home-page">
    <HomeHeader />

    <main id="main-content">
      <HomeBanner
        v-model="keyword"
        :featured-post="featuredPost"
        :post-count="posts.length"
        :loading="loading"
        @search="scrollToArticles"
      />

      <section class="editorial-statement" data-moment="word-highlight" aria-label="BlogHub 的写作理念">
        <p class="content-wrap wrap mo-wh__text">写作， 是把 复杂的 问题 <strong>讲清楚。</strong></p>
      </section>

      <div class="home-main content-wrap wrap">
        <section id="articles" class="articles-section" aria-labelledby="articles-title">
          <div class="section-heading">
            <div>
              <p class="section-kicker">Article index</p>
              <h2 id="articles-title">最新文章</h2>
            </div>
            <span class="result-count" aria-live="polite">{{ filteredPosts.length }} 篇文章</span>
          </div>

          <CategoryNav v-model="activeCategory" :categories="categories" />

          <div v-if="loadError" class="error-banner" role="alert">
            <div>
              <strong>文章暂时没有加载成功</strong>
              <p>{{ loadError }}</p>
            </div>
            <el-button @click="loadPosts">重新加载</el-button>
          </div>

          <div class="home-content">
            <PostList
              class="home-list"
              :posts="filteredPosts"
              :loading="loading"
              :has-filter="hasActiveFilter"
              :load-error="loadError"
              @clear-filter="clearFilter"
            />

            <aside class="home-aside" aria-label="博客侧栏">
              <SideProfile />
              <SideHotPosts :posts="hotPosts" :loading="loading" />
            </aside>
          </div>

          <div class="articles-cta">
            <p>
              <strong>有值得记录的技术实践？</strong>
              <span>从草稿开始，整理一篇能帮到别人的文章。</span>
            </p>
            <RouterLink class="write-article-link" to="/post/create">
              开始写作
              <el-icon aria-hidden="true"><ArrowRight /></el-icon>
            </RouterLink>
          </div>
        </section>
      </div>
    </main>

    <HomeFooter />
    <el-backtop :right="24" :bottom="24" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import type { PostInfo } from '@/types/post'
import { getPostList, getHotPosts } from '@/api/post'

import HomeHeader from '@/components/home/HomeHeader.vue'
import HomeBanner from '@/components/home/HomeBanner.vue'
import CategoryNav from '@/components/home/CategoryNav.vue'
import PostList from '@/components/home/PostList.vue'
import SideProfile from '@/components/home/SideProfile.vue'
import SideHotPosts from '@/components/home/SideHotPosts.vue'
import HomeFooter from '@/components/home/HomeFooter.vue'

const keyword = ref('')
const activeCategory = ref('All')
const posts = ref<PostInfo[]>([])
const hotPosts = ref<PostInfo[]>([])
const loading = ref(true)
const loadError = ref('')

const categories = computed(() => [
  'All',
  ...new Set(posts.value.map((post) => post.category).filter(Boolean)),
])

const featuredPost = computed(() => posts.value[0] ?? null)

const filteredPosts = computed(() => {
  const search = keyword.value.trim().toLowerCase()
  return posts.value.filter((post) => {
    const matchCategory = activeCategory.value === 'All' || post.category === activeCategory.value
    const searchable = [post.title, post.excerpt, post.category, ...post.tags].join(' ').toLowerCase()
    return matchCategory && (!search || searchable.includes(search))
  })
})

const hasActiveFilter = computed(() => activeCategory.value !== 'All' || !!keyword.value.trim())

function scrollToArticles() {
  document.getElementById('articles')?.scrollIntoView({ behavior: 'auto', block: 'start' })
}

function clearFilter() {
  keyword.value = ''
  activeCategory.value = 'All'
}

async function loadPosts() {
  loading.value = true
  loadError.value = ''
  const [listRes, hotRes] = await Promise.allSettled([getPostList(), getHotPosts(5)])

  if (listRes.status === 'fulfilled' && listRes.value.statusCode === 200) {
    posts.value = listRes.value.data ?? []
  } else {
    posts.value = []
    loadError.value = '请检查网络或后端服务，然后再试一次。'
    console.error('加载文章列表失败:', listRes)
  }

  if (hotRes.status === 'fulfilled' && hotRes.value.statusCode === 200) {
    hotPosts.value = hotRes.value.data ?? []
  } else {
    hotPosts.value = [...posts.value].sort((a, b) => b.views - a.views).slice(0, 5)
  }

  loading.value = false
}

onMounted(loadPosts)
</script>

<style scoped>
.home-page {
  min-height: 100vh;
}

.editorial-statement {
  display: flex;
  align-items: center;
  min-height: 320px;
  padding-block: 64px;
  background: var(--color-surface-soft);
}

.editorial-statement p {
  font-family: var(--font-display);
  font-size: clamp(34px, 4.5vw, 64px);
  line-height: 1.25;
  letter-spacing: var(--display-tracking-xl);
}

.editorial-statement strong {
  color: var(--p-action);
}

.home-main {
  padding-block: 96px 128px;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 40px;
}

.section-kicker {
  margin-bottom: 8px;
  color: var(--p-action);
  font-size: 13px;
  font-weight: 500;
}

.section-heading h2 {
  font-size: clamp(34px, 4vw, 48px);
  line-height: 1.15;
}

.result-count {
  padding-bottom: 6px;
  color: var(--color-muted);
  font-size: 14px;
}

.error-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.error-banner strong {
  font-weight: 500;
}

.error-banner p {
  margin-top: 4px;
  color: var(--color-muted);
  font-size: 14px;
}

.home-content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 32px;
  align-items: start;
}

.home-aside {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.articles-cta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-top: 56px;
  padding-top: 28px;
  border-top: 1px solid var(--color-border);
}

.articles-cta p {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.articles-cta strong {
  font-size: 18px;
  font-weight: 500;
}

.articles-cta span {
  color: var(--p-muted);
  font-size: 14px;
}

.write-article-link {
  display: inline-flex;
  min-height: 44px;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 20px;
  color: var(--p-action-ink);
  background: var(--p-action);
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-weight: 500;
  transition: background-color 150ms var(--ease), transform 150ms var(--ease);
}

.write-article-link:hover {
  background: var(--color-primary-dark);
  transform: translateY(-1px);
}

.write-article-link:active {
  transform: translateY(1px) scale(0.985);
}

@media (max-width: 1000px) {
  .home-content {
    grid-template-columns: 1fr;
  }

  .home-aside {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 639px) {
  .editorial-statement {
    min-height: 240px;
    padding-block: 48px;
  }

  .editorial-statement p {
    font-size: 36px;
  }

  .home-main {
    padding-block: 64px 96px;
  }

  .section-heading {
    margin-bottom: 32px;
  }

  .home-aside {
    grid-template-columns: 1fr;
  }

  .articles-cta {
    align-items: stretch;
    flex-direction: column;
    margin-top: 40px;
  }

  .write-article-link {
    width: 100%;
  }

  .error-banner {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
