import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  const theme = ref('light')
  const isDark = computed(() => theme.value === 'dark')

  const toggleTheme = () => {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
    applyTheme()
  }

  const setTheme = (newTheme) => {
    theme.value = newTheme
    applyTheme()
  }

  const applyTheme = () => {
    const html = document.documentElement
    if (theme.value === 'dark') {
      html.classList.add('dark')
      document.body.setAttribute('data-theme', 'dark')
    } else {
      html.classList.remove('dark')
      document.body.setAttribute('data-theme', 'light')
    }
  }

  const initTheme = () => {
    const savedTheme = localStorage.getItem('theme') || 'light'
    setTheme(savedTheme)
  }

  return {
    theme,
    isDark,
    toggleTheme,
    setTheme,
    applyTheme,
    initTheme
  }
}, {
  persist: {
    key: 'theme',
    storage: localStorage,
    paths: ['theme']
  }
})
