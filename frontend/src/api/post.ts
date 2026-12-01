// 文章相关接口：统一走 /api 前缀，响应结构与后端 ResponseMessage<T> 对应
import { useUserStore } from '@/stores/user'
import type { ApiResponse } from '@/utils/request'
import { request } from '@/utils/request'
import type { PostDraft, PostInfo, PostDetail } from '@/types/post'

// 创建文章（草稿或直接发布，由 status 字段决定）
export async function createPost(data: PostDraft): Promise<ApiResponse<number>> {
  return request<number>('post', { method: 'POST', body: data as unknown as Record<string, string> })
}

// 更新文章：编辑模式回显后保存
export async function updatePost(id: number, data: PostDraft): Promise<ApiResponse<number>> {
  return request<number>(`post/${id}`, { method: 'PUT', body: data as unknown as Record<string, string> })
}

// 获取文章用于编辑：返回 Markdown 原文，区别于列表/详情页的渲染 HTML
export async function getPostForEdit(id: number): Promise<ApiResponse<PostDraft>> {
  return request<PostDraft>(`post/${id}/edit`, { method: 'GET' })
}

export async function getPostList(): Promise<ApiResponse<PostInfo[]>> {
  return request<PostInfo[]>('post/list', { method: 'GET' })
}

// 热门文章（按浏览量排序）
export async function getHotPosts(limit = 5): Promise<ApiResponse<PostInfo[]>> {
  return request<PostInfo[]>(`post/hot?limit=${limit}`, { method: 'GET' })
}

// 获取文章详情（详情页浏览）：返回 Markdown 原文供渲染
export async function getPostDetail(id: number): Promise<ApiResponse<PostDetail>> {
  return request<PostDetail>(`post/${id}`, { method: 'GET' })
}

// 编辑器内图片上传：复用 MinIO 上传约定，返回预签名 URL 供 Markdown 直接引用
export async function uploadPostImage(file: File): Promise<string> {
  const userStore = useUserStore()

  // 上传文件由浏览器自动设置 multipart 边界，不手动指定 Content-Type
  const headers: Record<string, string> = {}
  if (userStore.token) {
    headers.Authorization = `Bearer ${userStore.token}`
  }

  const body = new FormData()
  body.append('file', file)

  const res = await fetch('/api/post/upload-img', {
    method: 'POST',
    headers,
    body,
  })

  // token 缺失或失效：与统一请求封装保持一致的处理方式
  if (res.status === 401 || res.status === 403) {
    userStore.logout()
    throw new Error('Unauthorized')
  }

  if (!res.ok) {
    throw new Error(`Upload failed (${res.status})`)
  }

  const result = (await res.json()) as ApiResponse<string>
  if (result.statusCode !== 200) {
    throw new Error(result.message || 'Upload failed')
  }

  return result.data
}
