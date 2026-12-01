// 用户相关接口：统一走 /api 前缀，响应结构与后端 ResponseMessage<T> 对应
import { useUserStore } from '@/stores/user'
import type { ApiResponse } from '@/utils/request'
import type { UserInfo } from '@/stores/userInfo'
import {request} from "@/utils/request";

export async function fetchUserInfoApi(): Promise<ApiResponse<UserInfo | null>> {
  const userStore = useUserStore()
  if (!userStore.token) {
    return { statusCode: 401, message: '未登录', data: null }
  }
  const res = await request<UserInfo | null>('user/info',{method:'GET'})
  return res
}



// 上传头像：前端请求已就绪，待后端补充 /user/avatar 接口后即可联调
// 约定：后端返回 data 为新头像的访问地址
export async function uploadAvatar(file: File): Promise<string> {
  const userStore = useUserStore()

  // 上传文件时由浏览器自动设置 multipart 边界，不手动指定 Content-Type
  const headers: Record<string, string> = {}
  if (userStore.token) {
    headers.Authorization = `Bearer ${userStore.token}`
  }

  const body = new FormData()
  body.append('file', file)

  const res = await fetch('/api/user/avatar', {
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
  // 业务失败（statusCode != 200）时 data 不是头像地址，按失败处理
  if (result.statusCode !== 200) {
    throw new Error(result.message || 'Upload failed')
  }
  return result.data
}
