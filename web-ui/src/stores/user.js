import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import apiService from '../services/api'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const sessionId = ref(localStorage.getItem('sessionId'))
  const isLoggedIn = computed(() => !!sessionId.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN' || user.value?.role === 'MANAGER')

  const login = async (username, password) => {
    try {
      const response = await apiService.login(username, password)
      sessionId.value = response.sessionId
      localStorage.setItem('sessionId', response.sessionId)
      
      // 获取用户信息
      await fetchUserInfo()
      
      return { success: true }
    } catch (error) {
      return { success: false, message: error.message || '登录失败' }
    }
  }

  const register = async (username, password, email) => {
    try {
      await apiService.register(username, password, email)
      return { success: true, message: '注册成功，请登录' }
    } catch (error) {
      return { success: false, message: error.message || '注册失败' }
    }
  }

  const logout = () => {
    user.value = null
    sessionId.value = null
    localStorage.removeItem('sessionId')
  }

  const fetchUserInfo = async () => {
    try {
      if (sessionId.value) {
        const userInfo = await apiService.getCurrentUserInfo()
        user.value = userInfo
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 如果获取用户信息失败，可能是session过期
      logout()
    }
  }

  // 初始化时获取用户信息
  if (sessionId.value) {
    fetchUserInfo()
  }

  return {
    user,
    sessionId,
    isLoggedIn,
    isAdmin,
    login,
    register,
    logout,
    fetchUserInfo
  }
})