<template>
  <div>
    <h2 style="margin-bottom: 20px; color: #303133;">在线考试</h2>
    
    <div class="card-container">
      <el-table :data="tableData" v-loading="loading" stripe empty-text="暂无可参加的考试">
        <el-table-column prop="name" label="考试名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="考试时长" width="120">
          <template #default="{ row }">
            {{ row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总分/及格分" width="120">
          <template #default="{ row }">
            {{ row.totalScore }} / {{ row.passScore }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEnter(row)">
              进入考试
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getExamList, startExam } from '@/api/exam'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamList({
      pageNum: queryForm.pageNum,
      pageSize: queryForm.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const handleEnter = async (row) => {
  ElMessageBox.confirm(`确定要进入考试「${row.name}」吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await startExam(row.id)
    if (res.code === 200) {
      router.push(`/exam-answer/${row.id}`)
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>
