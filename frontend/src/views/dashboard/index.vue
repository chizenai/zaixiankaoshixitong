<template>
  <div>
    <template v-if="notifications.length > 0">
      <div class="notification-banner">
        <div class="notification-icon">
          <el-icon><Bell /></el-icon>
        </div>
        <div class="notification-content">
          <div 
            v-for="(notice, index) in notifications" 
            :key="notice.id"
            class="notification-item"
            @click="showNotificationDetail(notice)"
          >
            <span class="notification-title">{{ notice.title }}</span>
            <span class="notification-time">{{ formatTime(notice.createTime) }}</span>
          </div>
        </div>
        <div class="notification-close" @click="closeNotificationBanner">
          <el-icon><Close /></el-icon>
        </div>
      </div>
    </template>
    
    <h2 style="margin-bottom: 20px; color: #303133;">欢迎使用在线考试系统</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ stats.examCount || 0 }}</div>
          <div class="stat-label">可用考试</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-value">{{ stats.myExamCount || 0 }}</div>
          <div class="stat-label">已完成考试</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-value">{{ stats.avgScore || 0 }}%</div>
          <div class="stat-label">平均得分率</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-value">{{ stats.wrongCount || 0 }}</div>
          <div class="stat-label">待复习错题</div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card-container">
          <h3 style="margin-bottom: 16px; color: #303133;">快捷操作</h3>
          <el-row :gutter="16">
            <template v-if="userStore.isTeacher">
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/question')">
                  <el-icon :size="36" style="color: #409eff;"><Collection /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">题库管理</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/exam-template')">
                  <el-icon :size="36" style="color: #67c23a;"><Document /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">试卷模板</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/exam')">
                  <el-icon :size="36" style="color: #e6a23c;"><Reading /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">考试管理</div>
                </el-card>
              </el-col>
            </template>
            <template v-if="userStore.isStudent">
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/exam-list')">
                  <el-icon :size="36" style="color: #409eff;"><EditPen /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">在线考试</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/my-exam')">
                  <el-icon :size="36" style="color: #67c23a;"><DocumentCopy /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">我的考试</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" style="cursor: pointer; text-align: center;" @click="$router.push('/wrong-analysis')">
                  <el-icon :size="36" style="color: #f56c6c;"><Warning /></el-icon>
                  <div style="margin-top: 12px; color: #606266;">错题分析</div>
                </el-card>
              </el-col>
            </template>
          </el-row>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="card-container">
          <h3 style="margin-bottom: 16px; color: #303133;">系统说明</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="当前用户">
              {{ userStore.userInfo?.nickname || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="用户角色">
              <el-tag :type="userRoleTag.type">
                {{ userRoleTag.label }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="功能说明">
              <div v-if="userStore.isTeacher">
                <p>• 题库管理：管理题目和分类</p>
                <p>• 试卷模板：创建组卷规则模板</p>
                <p>• 考试管理：创建和发布考试</p>
                <p>• 成绩统计：查看班级成绩分析</p>
              </div>
              <div v-else-if="userStore.isStudent">
                <p>• 在线考试：参加已发布的考试</p>
                <p>• 我的考试：查看历史考试记录</p>
                <p>• 错题分析：分析错题，查漏补缺</p>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
  
  <el-dialog v-model="detailDialogVisible" title="通知详情" width="600px">
    <div v-if="currentNotification" class="notification-detail">
      <div class="detail-header">
        <h3>{{ currentNotification.title }}</h3>
        <div class="detail-meta">
          <span>发布人：{{ currentNotification.creatorName || '系统' }}</span>
          <span>发布时间：{{ formatTime(currentNotification.createTime) }}</span>
        </div>
      </div>
      <el-divider />
      <div class="detail-content">
        <pre>{{ currentNotification.content }}</pre>
      </div>
    </div>
    
    <template #footer>
      <el-button @click="detailDialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, computed, ref } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyRecords, getWrongAnalysis } from '@/api/statistics'
import { getActiveNotifications } from '@/api/notification'

const userStore = useUserStore()

const stats = reactive({
  examCount: 0,
  myExamCount: 0,
  avgScore: 0,
  wrongCount: 0
})

const notifications = ref([])
const detailDialogVisible = ref(false)
const currentNotification = ref(null)

const userRoleTag = computed(() => {
  const role = userStore.userInfo?.role
  if (role === 1) {
    return { type: 'danger', label: '管理员' }
  } else if (role === 2) {
    return { type: 'warning', label: '教师' }
  } else {
    return { type: 'success', label: '学生' }
  }
})

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}

const showNotificationDetail = (notice) => {
  currentNotification.value = notice
  detailDialogVisible.value = true
}

const closeNotificationBanner = () => {
  notifications.value = []
}

const fetchNotifications = async () => {
  try {
    const res = await getActiveNotifications()
    if (res.code === 200) {
      notifications.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  fetchNotifications()
  
  try {
    if (userStore.isStudent) {
      const recordsRes = await getMyRecords()
      if (recordsRes.code === 200) {
        stats.myExamCount = recordsRes.data?.length || 0
        if (recordsRes.data?.length > 0) {
          const totalScore = recordsRes.data.reduce((sum, item) => {
            const rate = item.totalScore > 0 ? (item.score / item.totalScore) * 100 : 0
            return sum + rate
          }, 0)
          stats.avgScore = Math.round(totalScore / recordsRes.data.length)
        }
      }
      
      const wrongRes = await getWrongAnalysis()
      if (wrongRes.code === 200) {
        stats.wrongCount = wrongRes.data?.totalWrong || 0
      }
    }
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.notification-banner {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 12px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.notification-icon {
  margin-right: 12px;
  font-size: 24px;
  animation: bellRing 1s ease-in-out infinite;
}

@keyframes bellRing {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(15deg); }
  75% { transform: rotate(-15deg); }
}

.notification-content {
  flex: 1;
  overflow: hidden;
}

.notification-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.notification-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

.notification-title {
  font-weight: bold;
  margin-right: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-time {
  font-size: 12px;
  opacity: 0.8;
  white-space: nowrap;
}

.notification-close {
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background 0.3s;
}

.notification-close:hover {
  background: rgba(255, 255, 255, 0.2);
}

.notification-detail {
  padding: 10px 0;
}

.detail-header h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.detail-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.detail-content pre {
  margin: 0;
  padding: 0;
  font-family: inherit;
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.8;
  color: #606266;
}
</style>
