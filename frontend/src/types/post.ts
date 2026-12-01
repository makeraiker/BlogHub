// 文章信息类型：主页各组件共用
export interface PostInfo {
  id: number
  title: string
  excerpt: string
  cover: string
  category: string
  tags: string[]
  author: string
  date: string
  views: number
  comments: number
}

// 文章详情：详情页展示
export interface PostDetail {
  id: number
  title: string
  content: string     // Markdown 原文，用 md-editor-v3 的 MdPreview 渲染
  excerpt: string
  cover: string       // 后端代理 URL，可直接展示
  category: string
  tags: string[]
  author: string
  date: string
  views: number       // 浏览量
}

// 文章草稿：编辑器创建/更新提交时使用
export interface PostDraft {
  id?: number
  title: string
  content: string         // Markdown 原文
  excerpt: string         // 摘要，可为空，后端可基于正文自动生成
  cover: string           // MinIO 对象名（短），展示时由后端转预签名 URL
  category: string
  tags: string[]
  status: 'draft' | 'published'
}
