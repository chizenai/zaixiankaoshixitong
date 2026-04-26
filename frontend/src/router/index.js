import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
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
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线考试系统` : '在线考试系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      try {
        if (!userStore.userInfo) {
          const res = await userStore.getUserInfoAction()
          if (res.code !== 200) {
            next('/login')
            return
          }
        }
        
        if (to.meta.roles && to.meta.roles.length > 0) {
          const hasRole = to.meta.roles.includes(userStore.userInfo?.role)
          if (!hasRole) {
            next('/dashboard')
          } else {
            next()
          }
        } else {
          next()
        }
      } catch (error) {
        console.error('路由守卫错误:', error)
        next('/login')
      }
    }
  }
})

export default router
