<template>
  <div>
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
            <template v-if="userStore.isTeacher()">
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
            <template v-if="userStore.isStudent()">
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
              <div v-if="userStore.isTeacher()">
                <p>• 题库管理：管理题目和分类</p>
                <p>• 试卷模板：创建组卷规则模板</p>
                <p>• 考试管理：创建和发布考试</p>
                <p>• 成绩统计：查看班级成绩分析</p>
              </div>
              <div v-else-if="userStore.isStudent()">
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
</template>

<script setup>
import { onMounted, reactive, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyRecords, getWrongAnalysis } from '@/api/statistics'

const userStore = useUserStore()

const stats = reactive({
  examCount: 0,
  myExamCount: 0,
  avgScore: 0,
  wrongCount: 0
})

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

onMounted(async () => {
  try {
    if (userStore.isStudent()) {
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
