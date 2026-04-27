import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo, login, logout } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const roles = ref([])
  const permissions = ref([])

  const isAuthenticated = computed(() => !!token.value && !!userInfo.value)
  
  const isAdmin = computed(() => userInfo.value?.role === 1)
  const isTeacher = computed(() => userInfo.value?.role === 1 || userInfo.value?.role === 2)
  const isStudent = computed(() => userInfo.value?.role === 3)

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
    if (info) {
      roles.value = [info.role]
    }
  }

  const clearUserInfo = () => {
    userInfo.value = null
    roles.value = []
    permissions.value = []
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
      clearUserInfo()
      return { code: 500, message: '获取用户信息失败' }
    }
  }
  
  const logoutAction = async () => {
    try {
      await logout()
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      clearToken()
      clearUserInfo()
    }
  }

  const hasRole = (role) => {
    return roles.value.includes(role)
  }

  const hasAnyRole = (roleList) => {
    return roleList.some(role => hasRole(role))
  }

  const hasPermission = (permission) => {
    return permissions.value.includes(permission)
  }
  
  return {
    userInfo,
    token,
    roles,
    permissions,
    isAuthenticated,
    isAdmin,
    isTeacher,
    isStudent,
    setToken,
    clearToken,
    setUserInfo,
    clearUserInfo,
    loginAction,
    getUserInfoAction,
    logoutAction,
    hasRole,
    hasAnyRole,
    hasPermission
  }
}, {
  persist: {
    key: 'user',
    storage: localStorage,
    paths: ['userInfo', 'token', 'roles', 'permissions']
  }
})
