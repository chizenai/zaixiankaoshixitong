<template>
  <el-container style="height: 100vh;">
    <el-header class="layout-header">
      <div class="header-left">
        <el-icon :size="32" class="logo-icon">
          <Reading />
        </el-icon>
        <span class="app-title">在线考试系统</span>
      </div>
      
      <div class="header-right">
        <button class="theme-toggle-btn" @click="toggleTheme" title="切换主题">
          <el-icon v-if="!themeStore.isDark" :size="20"><Sunny /></el-icon>
          <el-icon v-else :size="20"><Moon /></el-icon>
        </button>
        
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" class="user-avatar">
              {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <span class="user-name">{{ userStore.userInfo?.nickname }}</span>
            <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="theme">
                <el-icon><Sunny /></el-icon>
                <span style="margin-left: 8px;">{{ themeStore.isDark ? '切换浅色' : '切换深色' }}</span>
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="200px" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          router
          :collapse="false"
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <template v-if="userStore.isTeacher">
            <el-menu-item index="/question">
              <el-icon><Collection /></el-icon>
              <span>题库管理</span>
            </el-menu-item>
            <el-menu-item index="/question-category">
              <el-icon><Menu /></el-icon>
              <span>题库分类</span>
            </el-menu-item>
            <el-menu-item index="/exam-template">
              <el-icon><Document /></el-icon>
              <span>试卷模板</span>
            </el-menu-item>
            <el-menu-item index="/exam">
              <el-icon><Reading /></el-icon>
              <span>考试管理</span>
            </el-menu-item>
            <el-menu-item index="/statistics">
              <el-icon><DataAnalysis /></el-icon>
              <span>成绩统计</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.isAdmin" index="/log">
              <el-icon><Document /></el-icon>
              <span>日志管理</span>
            </el-menu-item>
          </template>
          
          <template v-if="userStore.isStudent">
            <el-menu-item index="/exam-list">
              <el-icon><EditPen /></el-icon>
              <span>在线考试</span>
            </el-menu-item>
            <el-menu-item index="/my-exam">
              <el-icon><DocumentCopy /></el-icon>
              <span>我的考试</span>
            </el-menu-item>
            <el-menu-item index="/favorite">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/wrong-analysis">
              <el-icon><Warning /></el-icon>
              <span>错题分析</span>
            </el-menu-item>
          </template>
          
          <template v-else>
            <el-menu-item index="/favorite">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
          </template>
          
          <el-menu-item index="/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

const activeMenu = computed(() => route.path)

onMounted(() => {
  themeStore.initTheme()
})

const toggleTheme = () => {
  themeStore.toggleTheme()
}

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'theme') {
    toggleTheme()
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await userStore.logoutAction()
      router.push('/login')
    })
  }
}
</script>

<style scoped>
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  transition: all 0.3s ease;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-icon {
  color: var(--primary-color);
  margin-right: 12px;
  transition: color 0.3s ease;
}

.app-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-color);
  transition: color 0.3s ease;
}

.header-right {
  display: flex;
  align-items: center;
}

.theme-toggle-btn {
  margin-right: 16px;
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.theme-toggle-btn:hover {
  background: var(--hover-bg-color);
}

.theme-toggle-btn .el-icon {
  color: var(--text-secondary-color);
  transition: color 0.3s ease;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-avatar {
  background: var(--primary-color);
  transition: background-color 0.3s ease;
}

.user-name {
  margin-left: 8px;
  color: var(--text-secondary-color);
  transition: color 0.3s ease;
}

.dropdown-icon {
  margin-left: 4px;
  color: var(--text-secondary-color);
  transition: color 0.3s ease;
}

.layout-aside {
  transition: background-color 0.3s ease;
}

html.dark .theme-toggle-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}
</style>
