<template>
  <el-container style="height: 100vh;">
    <el-header style="display: flex; align-items: center; justify-content: space-between; background: #fff; box-shadow: 0 1px 4px rgba(0,21,41,.08); padding: 0 24px;">
      <div style="display: flex; align-items: center;">
        <el-icon :size="32" style="color: #409eff; margin-right: 12px;">
          <Reading />
        </el-icon>
        <span style="font-size: 20px; font-weight: 600; color: #303133;">在线考试系统</span>
      </div>
      
      <div style="display: flex; align-items: center;">
        <el-dropdown @command="handleCommand">
          <span style="display: flex; align-items: center; cursor: pointer;">
            <el-avatar :size="32" style="background: #409eff;">
              {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <span style="margin-left: 8px; color: #606266;">{{ userStore.userInfo?.nickname }}</span>
            <el-icon style="margin-left: 4px;"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="200px" style="background: #304156;">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          :collapse="false"
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <template v-if="userStore.isTeacher()">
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
          </template>
          
          <template v-if="userStore.isStudent()">
            <el-menu-item index="/exam-list">
              <el-icon><EditPen /></el-icon>
              <span>在线考试</span>
            </el-menu-item>
            <el-menu-item index="/my-exam">
              <el-icon><DocumentCopy /></el-icon>
              <span>我的考试</span>
            </el-menu-item>
            <el-menu-item index="/wrong-analysis">
              <el-icon><Warning /></el-icon>
              <span>错题分析</span>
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
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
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
