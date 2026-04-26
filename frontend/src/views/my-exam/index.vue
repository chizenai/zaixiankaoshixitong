<template>
  <div>
    <h2 style="margin-bottom: 20px; color: #303133;">我的考试</h2>
    
    <div class="card-container">
      <el-table :data="tableData" v-loading="loading" stripe empty-text="暂无考试记录">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="考试名称" width="200">
          <template #default="{ row }">
            <span>{{ getExamName(row.examId) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.score >= (row.passScore || 60) ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
              {{ row.score }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="isPassed" label="是否通过" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPassed === 1 ? 'success' : 'danger'">
              {{ row.isPassed === 1 ? '通过' : '未通过' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="correctCount" label="正确题数" width="100" />
        <el-table-column prop="wrongCount" label="错误题数" width="100" />
        <el-table-column prop="submitTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyRecords } from '@/api/statistics'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const examCache = ref({})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getExamName = (examId) => {
  return `考试 #${examId}`
}

const handleViewDetail = (row) => {
  router.push(`/exam-result/${row.id}`)
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyRecords()
    if (res.code === 200) {
      tableData.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
