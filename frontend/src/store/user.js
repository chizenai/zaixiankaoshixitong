import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, login, logout } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  const clearToken = () => {
    token.value = ''
    localStorage.removeItem('token')
  }
  
  const setUserInfo = (info) => {
    userInfo.value = info
  }
  
  const loginAction = async (loginForm) => {
    const res = await login(loginForm)
    if (res.code === 200) {
      setToken(res.data.token)
      setUserInfo(res.data)
    }
    return res
  }
  
  const getUserInfoAction = async () => {
    try {
      const res = await getUserInfo()
      if (res.code === 200) {
        setUserInfo(res.data)
      }
      return res
    } catch (error) {
      console.error('获取用户信息失败:', error)
      clearToken()
      setUserInfo(null)
      return { code: 500, message: '获取用户信息失败' }
    }
  }
  
  const logoutAction = async () => {
    await logout()
    clearToken()
    setUserInfo(null)
  }
  
  const isAdmin = () => {
    return userInfo.value?.role === 1
  }
  
  const isTeacher = () => {
    return userInfo.value?.role === 1 || userInfo.value?.role === 2
  }
  
  const isStudent = () => {
    return userInfo.value?.role === 3
  }
  
  return {
    userInfo,
    token,
    setToken,
    clearToken,
    setUserInfo,
    loginAction,
    getUserInfoAction,
    logoutAction,
    isAdmin,
    isTeacher,
    isStudent
  }
})
