// 统一请求封装：自动携带 token、解析后端统一响应格式、处理未认证跳转
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'

// 与后端 ResponseMessage<T> 对应的统一响应结构
export interface ApiResponse<T = unknown> {
  statusCode: number
  message: string
  data: T
}

interface RequestOptions {
  method?: string
  body?: Record<string, unknown>
}

export async function request<T = unknown>(path: string, options: RequestOptions = {}): Promise<ApiResponse<T>> {
  const userStore = useUserStore()

  // 已登录则自动携带 token，后端 JwtAuthenticationFilter 会解析
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  }
  if (userStore.token) {
    headers.Authorization = `Bearer ${userStore.token}`
  }

  const res = await fetch(`/api${path}`, {
    method: options.method ?? 'POST',
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined,
  })

  // token 缺失或失效：清除本地状态并回登录页
  if (res.status === 401 || res.status === 403) {
    userStore.logout()
    ElMessage.warning('请先登录')
    router.push('/login')
    throw new Error('Unauthorized')
  }

  if (!res.ok) {
    throw new Error(`Request failed (${res.status})`)
  }

  // 空响应体兜底：避免 json() 解析空字符串抛 SyntaxError
  const text = await res.text()
  if (!text) {
    return { statusCode: res.status, message: 'Empty response body', data: null } as ApiResponse<T>
  }
  return JSON.parse(text) as ApiResponse<T>
}
