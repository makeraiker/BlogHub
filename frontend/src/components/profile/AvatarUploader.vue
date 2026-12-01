<template>
  <el-dialog
    v-model="visible"
    title="更换头像"
    width="420px"
    :close-on-click-modal="false"
    @closed="resetSelection"
  >
    <!-- 预览区：未选择新图时显示当前头像 -->
    <div class="preview">
      <el-avatar :size="120" class="preview-avatar">
        <img :src="previewUrl ?? currentAvatar" alt="avatar preview" />
      </el-avatar>
      <p class="tip">支持 JPG / PNG 图片，大小不超过 2MB。</p>
    </div>

    <!-- 选择文件：仅本地校验与预览，确认时统一上传 -->
    <div class="select-row">
      <el-upload
        :auto-upload="false"
        :show-file-list="false"
        accept="image/png,image/jpeg"
        :on-change="handleFileChange"
      >
        <el-button>选择图片</el-button>
      </el-upload>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!file" :loading="uploading" @click="handleConfirm">
        确认
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { UploadFile } from 'element-plus'
import { uploadAvatar } from '@/api/user'

// 当前头像地址，用于未选择新图时的预览兜底
defineProps<{ currentAvatar: string }>()

// 弹窗显示状态，v-model 双向绑定到父组件
const visible = defineModel<boolean>({ default: false })

// 上传成功后把新头像地址抛给父组件
const emit = defineEmits<{ (e: 'uploaded', url: string): void }>()

// 待上传文件与本地预览地址
const file = ref<File | null>(null)
const previewUrl = ref<string | null>(null)
const uploading = ref(false)

// 选择文件：类型与大小校验通过后生成本地预览
function handleFileChange(uploadFile: UploadFile) {
  const raw = uploadFile.raw
  if (!raw) return

  const isImage = ['image/jpeg', 'image/png'].includes(raw.type)
  if (!isImage) {
    ElMessage.error('仅支持 JPG / PNG 图片。')
    return
  }

  const isLt2M = raw.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB。')
    return
  }

  // 替换预览时释放旧的 object URL
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  file.value = raw
  previewUrl.value = URL.createObjectURL(raw)
}

// 确认上传：调用后端接口，成功后通知父组件
async function handleConfirm() {
  if (!file.value) return

  uploading.value = true
  try {
    const url = await uploadAvatar(file.value)
    emit('uploaded', url)
    visible.value = false
  } catch {
    ElMessage.error('上传失败，请重试。')
  } finally {
    uploading.value = false
  }
}

// 弹窗关闭后清空选择状态
function resetSelection() {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }
  file.value = null
  previewUrl.value = null
}
</script>

<style scoped>
.preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 8px 0 4px;
}

.preview-avatar {
  background: #f5f7fa;
  overflow: hidden;
  border: 3px solid #f0f2f5;
}

.tip {
  margin: 0;
  font-size: 12px;
  color: #8492a6;
}

.select-row {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}
</style>
