<template>
  <div style="min-height: 100vh; background: #f0f2f5; padding: 40px;">
    <div class="card-container" style="max-width: 800px; margin: 0 auto;">
      <div style="text-align: center; margin-bottom: 32px;">
        <el-icon v-if="examRecord?.isPassed === 1" :size="80" style="color: #67c23a;">
          <CircleCheck />
        </el-icon>
        <el-icon v-else :size="80" style="color: #f56c6c;">
          <CircleClose />
        </el-icon>
        <h2 style="margin-top: 16px; color: #303133;">
          考试{{ examRecord?.isPassed === 1 ? '通过' : '未通过' }}
        </h2>
      </div>
      
      <el-descriptions :column="3" border style="margin-bottom: 24px;">
        <el-descriptions-item label="考试名称">{{ exam?.name }}</el-descriptions-item>
        <el-descriptions-item label="得分">
          <span :style="{ color: examRecord?.isPassed === 1 ? '#67c23a' : '#f56c6c', fontSize: '20px', fontWeight: 'bold' }">
            {{ examRecord?.score }}
          </span>
          <span style="color: #909399;"> / {{ examRecord?.totalScore }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="用时">
          {{ formatDuration(examRecord?.duration) }}
        </el-descriptions-item>
        <el-descriptions-item label="正确题数">
          <el-tag type="success">{{ examRecord?.correctCount }} 题</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="错误题数">
          <el-tag type="danger">{{ examRecord?.wrongCount }} 题</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
          {{ formatTime(examRecord?.submitTime) }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">答题详情</el-divider>
      
      <div v-if="details.length > 0">
        <div
          v-for="(item, index) in details"
          :key="index"
          class="question-card"
          style="margin-bottom: 16px;"
        >
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
            <div style="display: flex; align-items: center;">
              <span class="question-number">{{ index + 1 }}</span>
              <span class="question-type-tag">{{ getQuestionTypeName(item.question?.type) }}</span>
              <span style="color: #909399; font-size: 14px;">({{ item.answerRecord?.score }}分)</span>
            </div>
            <el-tag :type="item.answerRecord?.isCorrect === 1 ? 'success' : 'danger'">
              {{ item.answerRecord?.isCorrect === 1 ? '正确' : '错误' }}
              <span style="margin-left: 8px;">{{ item.answerRecord?.userScore || 0 }}分</span>
            </el-tag>
          </div>
          
          <div style="margin-bottom: 12px; line-height: 1.6;">{{ item.question?.title }}</div>
          
          <div v-if="item.question?.options" style="margin-bottom: 12px;">
            <div v-for="opt in parseOptions(item.question.options)" :key="opt.label" style="margin-bottom: 4px;">
              <span style="font-weight: 600;">{{ opt.label }}.</span>
              <span>{{ opt.content }}</span>
            </div>
          </div>
          
          <el-divider style="margin: 12px 0;" />
          
          <div style="display: flex; justify-content: space-between;">
            <div>
              <span style="color: #909399; margin-right: 8px;">您的答案：</span>
              <span :style="{ color: item.answerRecord?.isCorrect === 1 ? '#67c23a' : '#f56c6c' }">
                {{ item.answerRecord?.userAnswer || '未作答' }}
              </span>
            </div>
            <div v-if="item.answerRecord?.isCorrect !== 1">
              <span style="color: #909399; margin-right: 8px;">正确答案：</span>
              <span style="color: #67c23a;">{{ item.answerRecord?.correctAnswer }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="暂无答题详情" />
      
      <div style="text-align: center; margin-top: 24px;">
        <el-button type="primary" @click="$router.push('/exam-list')">
          返回考试列表
        </el-button>
        <el-button @click="$router.push('/my-exam')">
          查看历史记录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getExamDetail } from '@/api/statistics'
import dayjs from 'dayjs'

const route = useRoute()
const examRecordId = computed(() => route.params.examRecordId)

const examRecord = ref(null)
const exam = ref(null)
const details = ref([])

const getQuestionTypeName = (type) => {
  const types = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题', 5: '简答题', 6: '论述题' }
  return types[type] || '未知'
}

const parseOptions = (options) => {
  if (!options) return []
  try {
    return JSON.parse(options)
  } catch {
    return []
  }
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const formatDuration = (seconds) => {
  if (!seconds) return '-'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}分${s}秒`
}

onMounted(async () => {
  const res = await getExamDetail(examRecordId.value)
  if (res.code === 200) {
    examRecord.value = res.data.record
    exam.value = res.data.exam
    details.value = res.data.details || []
  }
})
</script>
