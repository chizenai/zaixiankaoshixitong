import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404 - 页面不存在', public: true }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '403 - 无权限访问', public: true }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'question',
        name: 'Question',
        component: () => import('@/views/question/index.vue'),
        meta: { title: '题库管理', icon: 'Collection', roles: [1, 2] }
      },
      {
        path: 'question-category',
        name: 'QuestionCategory',
        component: () => import('@/views/question-category/index.vue'),
        meta: { title: '题库分类', icon: 'Menu', roles: [1, 2] }
      },
      {
        path: 'exam-template',
        name: 'ExamTemplate',
        component: () => import('@/views/exam-template/index.vue'),
        meta: { title: '试卷模板', icon: 'Document', roles: [1, 2] }
      },
      {
        path: 'exam',
        name: 'Exam',
        component: () => import('@/views/exam/index.vue'),
        meta: { title: '考试管理', icon: 'Reading', roles: [1, 2] }
      },
      {
        path: 'exam-list',
        name: 'ExamList',
        component: () => import('@/views/exam-list/index.vue'),
        meta: { title: '在线考试', icon: 'EditPen', roles: [3] }
      },
      {
        path: 'exam-answer/:examId',
        name: 'ExamAnswer',
        component: () => import('@/views/exam-answer/index.vue'),
        meta: { title: '在线答题', hidden: true }
      },
      {
        path: 'exam-result/:examRecordId',
        name: 'ExamResult',
        component: () => import('@/views/exam-result/index.vue'),
        meta: { title: '考试结果', hidden: true }
      },
      {
        path: 'my-exam',
        name: 'MyExam',
        component: () => import('@/views/my-exam/index.vue'),
        meta: { title: '我的考试', icon: 'DocumentCopy', roles: [3] }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '成绩统计', icon: 'DataAnalysis', roles: [1, 2] }
      },
      {
        path: 'wrong-analysis',
        name: 'WrongAnalysis',
        component: () => import('@/views/wrong-analysis/index.vue'),
        meta: { title: '错题分析', icon: 'Warning', roles: [3] }
      },
      {
        path: 'favorite',
        name: 'Favorite',
        component: () => import('@/views/favorite/index.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '通知管理', icon: 'Bell', roles: [1, 2] }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/log/index.vue'),
        meta: { title: '日志管理', icon: 'Document', roles: [1] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

let isLoading = false

const handleUnauthenticated = (to, next) => {
  if (to.meta?.public) {
    next()
  } else {
    ElMessage.warning('请先登录')
    next({ name: 'Login', query: { redirect: to.fullPath } })
  }
}

const handleInsufficientPermission = (to, next) => {
  if (to.meta?.public) {
    next()
  } else {
    ElMessage.error('您没有权限访问此页面')
    next({ name: 'Forbidden' })
  }
}

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线考试系统` : '在线考试系统'
  
  const userStore = useUserStore()
  const themeStore = useThemeStore()
  
  if (!themeStore.isDark.value) {
    themeStore.initTheme()
  }
  
  const token = localStorage.getItem('token')
  const isAuthenticated = token && userStore.isAuthenticated
  
  if (to.path === '/login') {
    if (isAuthenticated) {
      next('/dashboard')
      return
    }
    next()
    return
  }
  
  if (to.meta?.public) {
    next()
    return
  }
  
  if (!token) {
    handleUnauthenticated(to, next)
    return
  }
  
  if (!userStore.userInfo) {
    try {
      const res = await userStore.getUserInfoAction()
      if (res.code !== 200) {
        handleUnauthenticated(to, next)
        return
      }
    } catch (error) {
      console.error('路由守卫错误:', error)
      handleUnauthenticated(to, next)
      return
    }
  }
  
  if (to.meta?.roles && to.meta.roles.length > 0) {
    const hasRole = userStore.hasAnyRole(to.meta.roles)
    if (!hasRole) {
      handleInsufficientPermission(to, next)
      return
    }
  }
  
  next()
})

router.afterEach((to, from) => {
  isLoading = false
})

router.onError((error) => {
  console.error('路由错误:', error)
  ElMessage.error('页面加载失败，请刷新重试')
})

export default router
