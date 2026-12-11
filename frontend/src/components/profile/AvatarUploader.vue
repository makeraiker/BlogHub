<template>
  <el-dialog
    v-model="visible"
    title="更换头像"
    width="min(420px, calc(100vw - 32px))"
    :close-on-click-modal="false"
    @closed="resetSelection"
  >
    <div class="preview">
      <el-avatar :size="120" class="preview-avatar">
        <img :src="previewUrl ?? currentAvatar" alt="新头像预览" />
      </el-avatar>
      <p class="tip">支持 JPG / PNG 图片，大小不超过 2MB。</p>
    </div>

    <div class="select-row">
      <el-upload :auto-upload="false" :show-file-list="false" accept="image/png,image/jpeg" :on-change="handleFileChange">
        <el-button>选择图片</el-button>
      </el-upload>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!file" :loading="uploading" @click="handleConfirm">上传头像</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { UploadFile } from 'element-plus'
import { uploadAvatar } from '@/api/user'

defineProps<{ currentAvatar: string }>()
const visible = defineModel<boolean>({ default: false })
const emit = defineEmits<{ (e: 'uploaded', url: string): void }>()
const file = ref<File | null>(null)
const previewUrl = ref<string | null>(null)
const uploading = ref(false)

function handleFileChange(uploadFile: UploadFile) {
  const raw = uploadFile.raw
  if (!raw) return
  if (!['image/jpeg', 'image/png'].includes(raw.type)) {
    ElMessage.error('仅支持 JPG / PNG 图片。')
    return
  }
  if (raw.size / 1024 / 1024 >= 2) {
    ElMessage.error('图片大小不能超过 2MB。')
    return
  }
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  file.value = raw
  previewUrl.value = URL.createObjectURL(raw)
}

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

function resetSelection() {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  file.value = null
  previewUrl.value = null
}
</script>

<style scoped>
.preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 8px 0 4px;
}

.preview-avatar {
  overflow: hidden;
  background: var(--color-surface-soft);
  border: 1px solid var(--color-border);
}

.tip {
  color: var(--color-muted);
  font-size: 13px;
  text-align: center;
}

.select-row {
  display: flex;
  justify-content: center;
  margin-top: 12px;
}
</style>
