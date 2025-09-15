import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import httpApiService from '../services/httpApi'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const sessionToken = ref(localStorage.getItem('sessionToken'))
  const isLoggedIn = computed(() => !!sessionToken.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN' || user.value?.role === 'MANAGER')

  const login = async (username, password) => {
    try {
      const response = await httpApiService.login(username, password)
      sessionToken.value = response.sessionToken
      
      // 获取用户信息
      await fetchUserInfo()
      
      return { success: true }
    } catch (error) {
      return { success: false, message: error.message || '登录失败' }
    }
  }

  const register = async (username, password, email) => {
    try {
      await httpApiService.register(username, password, email)
      return { success: true, message: '注册成功，请登录' }
    } catch (error) {
      return { success: false, message: error.message || '注册失败' }
    }
  }

  const logout = () => {
    user.value = null
    sessionToken.value = null
    httpApiService.disconnect()
  }

  const fetchUserInfo = async () => {
    try {
      if (sessionToken.value) {
        const userInfo = await httpApiService.getUserInfo()
        user.value = userInfo
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 如果获取用户信息失败，可能是session过期
      logout()
    }
  }

  // 初始化时获取用户信息
  if (sessionToken.value) {
    fetchUserInfo()
  }

  return {
    user,
    sessionToken,
    isLoggedIn,
    isAdmin,
    login,
    register,
    logout,
    fetchUserInfo
  }
})