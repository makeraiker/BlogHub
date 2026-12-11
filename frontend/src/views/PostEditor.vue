<template>
  <div class="post-editor-page">
    <!-- 顶部工具栏：返回 + 操作按钮 -->
    <header class="editor-toolbar">
      <div class="toolbar-inner">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>

        <div class="toolbar-title">
          {{ postId ? '编辑文章' : '新建文章' }}
        </div>

        <div class="toolbar-actions">
          <el-button plain :loading="saving" @click="handleSave('draft')">
            保存草稿
          </el-button>
          <el-button type="primary" :loading="publishing" @click="handleSave('published')">
            发布文章
          </el-button>
        </div>
      </div>
    </header>

    <main class="editor-main">
      <!-- 左侧主区 -->
      <div class="editor-left">
        <!-- 标题 -->
        <el-input
          v-model="form.title"
          class="title-input"
          placeholder="为你的文章写一个引人注目的标题..."
          maxlength="120"
          show-word-limit
          :input-style="{ fontSize: '24px', fontWeight: 700, height: '56px' }"
        />

        <!-- 封面上传 -->
        <div class="cover-uploader">
          <div class="cover-label">封面图</div>
          <el-upload
            class="cover-area"
            :show-file-list="false"
            :auto-upload="false"
            accept="image/png,image/jpeg"
            :on-change="handleCoverChange"
          >
            <img v-if="coverPreview" :src="coverPreview" class="cover-preview" alt="cover" />
            <div v-else class="cover-placeholder">
              <el-icon class="cover-icon"><Plus /></el-icon>
              <span>点击上传封面（JPG/PNG，≤5MB）</span>
            </div>
          </el-upload>
          <el-button
            v-if="coverPreview"
            link
            type="danger"
            class="cover-remove"
            @click="removeCover"
          >
            移除封面
          </el-button>
        </div>

        <!-- Markdown 编辑器 -->
        <div class="editor-wrapper">
          <MdEditor
            v-model="form.content"
            :toolbars-exclude="['github', 'save', 'pageFullscreen', 'catalog']"
            :preview="true"
            :style="{ height: '560px' }"
            placeholder="用 Markdown 开始创作..."
            @on-upload-img="handleUploadImg"
          />
        </div>
      </div>

      <!-- 右侧边栏：发布设置 -->
      <aside class="editor-aside">
        <div class="aside-card">
          <h3 class="aside-title">发布设置</h3>

          <!-- 分类 -->
          <div class="form-row">
            <label class="form-label">分类</label>
            <el-select v-model="form.category" placeholder="请选择分类" class="full-width">
              <el-option
                v-for="cat in categories"
                :key="cat"
                :label="cat"
                :value="cat"
              />
            </el-select>
          </div>

          <!-- 标签 -->
          <div class="form-row">
            <label class="form-label">标签</label>
            <el-input
              v-model="tagInput"
              placeholder="输入标签后按回车添加"
              class="full-width"
              @keyup.enter="addTag"
            />
            <div v-if="form.tags.length" class="tag-list">
              <el-tag
                v-for="tag in form.tags"
                :key="tag"
                closable
                class="tag-item"
                @close="removeTag(tag)"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <!-- 摘要 -->
          <div class="form-row">
            <label class="form-label">摘要</label>
            <el-input
              v-model="form.excerpt"
              type="textarea"
              :rows="4"
              maxlength="300"
              show-word-limit
              placeholder="选填，留空时根据正文自动生成。"
            />
          </div>

          <!-- 状态显示 -->
          <div class="form-row status-row">
            <label class="form-label">状态</label>
            <div class="status-badge" :class="form.status">
              {{ form.status === 'published' ? '已发布' : '草稿' }}
            </div>
          </div>
        </div>

        <!-- 提示卡片 -->
        <div class="aside-card tip-card">
          <h3 class="aside-title">提示</h3>
          <ul class="tip-list">
            <li>使用 <code>```</code> 包裹代码即可获得语法高亮。</li>
            <li>直接将图片粘贴进编辑器，会自动上传。</li>
            <li>先保存为草稿，方便稍后继续编辑。</li>
          </ul>
        </div>
      </aside>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import type { UploadFile } from 'element-plus'
import { createPost, updatePost, getPostForEdit, uploadPostImage } from '@/api/post'
import type { PostDraft } from '@/types/post'

// 编辑模式：从路由 query 获取 id（/post/create 无 id，/post/edit?id=123 带回显）
const route = useRoute()
const router = useRouter()
const postId = ref<number | null>(null)
if (route.query.id) {
  postId.value = Number(route.query.id)
}

// 表单数据
const form = ref<PostDraft>({
  title: '',
  content: '',
  excerpt: '',
  cover: '',
  category: '',
  tags: [],
  status: 'draft',
})

// 分类候选（后续可改为接口拉取）
const categories = ['Frontend', 'Backend', 'Database', 'DevOps', 'Tutorial', 'Essay']

// 标签输入：临时变量，回车后并入 form.tags
const tagInput = ref('')

// 封面预览地址
const coverPreview = ref('')
const coverFile = ref<File | null>(null)

// 提交状态
const saving = ref(false)
const publishing = ref(false)

// ---------- 标签 ----------
function addTag() {
  const tag = tagInput.value.trim()
  if (!tag) return
  if (form.value.tags.includes(tag)) {
    ElMessage.warning('该标签已存在')
    return
  }
  if (form.value.tags.length >= 8) {
    ElMessage.warning('最多添加 8 个标签')
    return
  }
  form.value.tags.push(tag)
  tagInput.value = ''
}

function removeTag(tag: string) {
  form.value.tags = form.value.tags.filter((t) => t !== tag)
}

// ---------- 封面 ----------
function handleCoverChange(uploadFile: UploadFile) {
  const raw = uploadFile.raw
  if (!raw) return

  if (!['image/jpeg', 'image/png'].includes(raw.type)) {
    ElMessage.error('仅支持 JPG / PNG 图片。')
    return
  }

  if (raw.size / 1024 / 1024 > 5) {
    ElMessage.error('图片大小不能超过 5MB。')
    return
  }

  // 释放旧的预览地址，避免内存泄漏
  if (coverPreview.value && coverPreview.value.startsWith('blob:')) {
    URL.revokeObjectURL(coverPreview.value)
  }
  coverFile.value = raw
  coverPreview.value = URL.createObjectURL(raw)
  // 表单封面字段在提交时由后端处理：前端先存文件，提交时单独上传或合并
  // 这里暂用本地预览地址占位，提交前会清空由接口处理
}

function removeCover() {
  if (coverPreview.value && coverPreview.value.startsWith('blob:')) {
    URL.revokeObjectURL(coverPreview.value)
  }
  coverFile.value = null
  coverPreview.value = ''
  form.value.cover = ''
}

// ---------- 编辑器图片上传 ----------
async function handleUploadImg(files: File[], callback: (urls: string[]) => void) {
  if (!files.length) return

  try {
    const urls: string[] = []
    for (const file of files) {
      const url = await uploadPostImage(file)
      urls.push(url)
    }
    callback(urls)
  } catch {
    ElMessage.error('图片上传失败，请重试。')
  }
}

// ---------- 保存 / 发布 ----------
async function handleSave(status: 'draft' | 'published') {
  if (!form.value.title.trim()) {
    ElMessage.warning('标题不能为空。')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.warning('正文不能为空。')
    return
  }
  if (status === 'published' && !form.value.category) {
    ElMessage.warning('发布前请先选择分类。')
    return
  }

  const isPublish = status === 'published'
  const loading = isPublish ? publishing : saving
  loading.value = true

  // 同步状态到表单
  form.value.status = status

  try {
    // 若选了新封面文件，先上传拿代理 URL（永不过期，可直接存库）
    if (coverFile.value) {
      form.value.cover = await uploadPostImage(coverFile.value)
    }

    const payload = { ...form.value }

    if (postId.value) {
      await updatePost(postId.value, payload)
      ElMessage.success(isPublish ? '文章已发布！' : '草稿已保存。')
    } else {
      const res = await createPost(payload)
      if (res.statusCode === 200 && res.data) {
        postId.value = res.data
        ElMessage.success(isPublish ? '文章已发布！' : '草稿已保存。')
      } else {
        ElMessage.error(res.message || '保存失败。')
        return
      }
    }

    // 保存成功后，封面预览切换为后端代理 URL（blob URL 刷新后失效）
    if (form.value.cover) {
      coverPreview.value = form.value.cover
      coverFile.value = null
    }

    // 发布成功后跳回主页或文章详情
    if (isPublish) {
      router.push('/home')
    }
  } catch {
    ElMessage.error('网络错误，请重试。')
  } finally {
    loading.value = false
  }
}

// ---------- 编辑模式回显 ----------
async function loadPostForEdit() {
  if (!postId.value) return
  try {
    const res = await getPostForEdit(postId.value)
    if (res.statusCode === 200 && res.data) {
      form.value = res.data
      // 若有封面，用后端给的预签名 URL 预览
      if (form.value.cover) {
        coverPreview.value = form.value.cover
      }
    } else {
      ElMessage.error(res.message || '加载文章失败。')
      router.push('/home')
    }
  } catch {
    ElMessage.error('加载文章失败。')
    router.push('/home')
  }
}

// ---------- 离开提醒 ----------
function beforeUnloadHandler(e: BeforeUnloadEvent) {
  if (form.value.title || form.value.content) {
    e.preventDefault()
    e.returnValue = ''
  }
}

function goBack() {
  if (form.value.title || form.value.content) {
    ElMessageBox.confirm('你有未保存的修改，确定要离开吗？', '提示', {
      confirmButtonText: '离开',
      cancelButtonText: '取消',
      type: 'warning',
    })
      .then(() => router.back())
      .catch(() => {})
  } else {
    router.back()
  }
}

onMounted(() => {
  loadPostForEdit()
  window.addEventListener('beforeunload', beforeUnloadHandler)
})
</script>

<style scoped>
.post-editor-page {
  min-height: 100vh;
}

.editor-toolbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: var(--color-background);
  border-bottom: 1px solid var(--color-border);
}

.toolbar-inner {
  width: min(calc(100% - 2 * var(--gut)), var(--wrap));
  min-height: var(--nav-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-inline: auto;
}

.toolbar-title {
  font-size: 18px;
  font-weight: 500;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

.editor-main {
  width: min(calc(100% - 2 * var(--gut)), var(--wrap));
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 32px;
  align-items: start;
  margin-inline: auto;
  padding-block: 40px 96px;
}

.editor-left {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.title-input :deep(.el-input__wrapper) {
  min-height: 64px;
  padding: 0 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: none;
}

.title-input :deep(.el-input__inner) {
  font-family: var(--font-display);
  letter-spacing: -0.02em;
}

.cover-uploader,
.aside-card {
  padding: 24px;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.cover-label,
.form-label {
  display: block;
  margin-bottom: 10px;
  color: var(--p-ink);
  font-size: 14px;
  font-weight: 500;
}

.cover-area {
  width: 100%;
}

.cover-area :deep(.el-upload) {
  width: 100%;
  display: block;
}

.cover-preview {
  width: 100%;
  max-height: 280px;
  display: block;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.cover-placeholder {
  height: 180px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--color-muted);
  background: var(--color-surface-soft);
  border: 1px dashed var(--color-border-strong);
  border-radius: var(--radius-md);
  font-size: 14px;
  transition:
    color 150ms var(--ease),
    border-color 150ms var(--ease),
    background-color 150ms var(--ease);
}

.cover-placeholder:hover {
  color: var(--p-action);
  background: var(--el-color-primary-light-9);
  border-color: var(--p-action);
}

.cover-icon {
  font-size: 28px;
}

.cover-remove {
  margin-top: 12px;
}

.editor-wrapper {
  overflow: hidden;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.editor-wrapper :deep(.md-editor) {
  background: var(--color-surface);
  border: none;
  font-family: var(--font-text);
}

.editor-wrapper :deep(.md-editor-toolbar) {
  border-bottom-color: var(--color-border);
}

.editor-aside {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.aside-title {
  margin-bottom: 20px;
  font-size: 20px;
}

.form-row {
  margin-bottom: 20px;
}

.form-row:last-child {
  margin-bottom: 0;
}

.full-width {
  width: 100%;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.tag-item {
  color: var(--p-action);
  background: var(--el-color-primary-light-9);
  border: none;
}

.status-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.status-row .form-label {
  margin-bottom: 0;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
}

.status-badge.draft {
  color: var(--color-muted);
  background: var(--color-surface-soft);
  border: 1px solid var(--color-border);
}

.status-badge.published {
  color: #237044;
  background: #edf7f0;
  border: 1px solid #cce8d6;
}

.tip-card {
  background: var(--color-surface-soft);
}

.tip-list {
  padding-left: 18px;
  color: var(--color-muted);
  font-size: 14px;
  line-height: 1.85;
}

.tip-list code {
  padding: 2px 6px;
  color: var(--p-action);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 4px;
  font-size: 13px;
}

@media (max-width: 1000px) {
  .editor-main {
    grid-template-columns: 1fr;
  }

  .editor-aside {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 639px) {
  .toolbar-inner {
    flex-wrap: wrap;
    gap: 8px;
    padding-block: 8px 12px;
  }

  .toolbar-title {
    flex: 1;
    text-align: center;
    font-size: 16px;
  }

  .toolbar-actions {
    width: 100%;
  }

  .toolbar-actions .el-button {
    flex: 1;
  }

  .editor-main {
    padding-block: 24px 64px;
  }

  .editor-aside {
    grid-template-columns: 1fr;
  }

  .cover-uploader,
  .aside-card {
    padding: 20px;
  }
}
</style>
