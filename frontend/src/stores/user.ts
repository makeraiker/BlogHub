// stores/user.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { UserInfo } from './userInfo';
import { fetchUserInfoApi } from '../api/user';

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') ?? '')
  const userInfo = ref<UserInfo | null>(null)

  function setToken(t: string) {
    token.value = t
    localStorage.setItem('token', t)   // 刷新页面不丢
  }
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }
  async function fetchUserInfo() {
    try{
      const res = await fetchUserInfoApi()
      if (res.statusCode === 200) {
        userInfo.value = res.data as UserInfo
      }else {
        userInfo.value = null
      }
    } catch (error) {
      logout()
    }
  }
  return { token, userInfo,setToken, logout, fetchUserInfo }
})