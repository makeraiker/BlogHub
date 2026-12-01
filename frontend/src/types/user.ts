// 用户信息类型：用户主页各组件共用
export interface UserProfile {
  username: string
  avatar: string
  cover: string
  bio: string
  location: string
  email: string
  joinDate: string
  posts: number
  followers: number
  following: number
  likes: number
  skills: string[]
}
