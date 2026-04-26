<template>
  <div>
    <h2 style="margin-bottom: 20px; color: #303133;">成绩统计</h2>
    
    <div class="card-container mb-20">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="考试">
          <el-select v-model="queryForm.examId" placeholder="请选择考试" clearable style="width: 300px;">
            <el-option v-for="exam in examList" :key="exam.id" :label="exam.name" :value="exam.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-if="queryForm.examId" class="card-container">
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="6">
          <div class="stat-card blue">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">参考人数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card green">
            <div class="stat-value">{{ statistics.avgScore || 0 }}%</div>
            <div class="stat-label">平均分率</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value">{{ statistics.maxScore || 0 }} / {{ statistics.minScore || 0 }}</div>
            <div class="stat-label">最高分 / 最低分</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card orange">
            <div class="stat-value">{{ statistics.passRate || 0 }}%</div>
            <div class="stat-label">及格率</div>
          </div>
        </el-col>
      </el-row>
      
      <el-divider />
      
      <h3 style="margin-bottom: 16px;">分数段分布</h3>
      <div v-if="Object.keys(statistics.scoreSegments || {}).length > 0">
        <el-row :gutter="10">
          <el-col v-for="(count, segment) in statistics.scoreSegments" :key="segment" :span="4">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #409eff;">
                  {{ count }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  {{ segment }}分
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无统计数据" />
    </div>
    
    <el-divider />
    
    <div class="card-container">
      <h3 style="margin-bottom: 16px;">排名列表</h3>
      <el-table :data="ranking" v-loading="rankingLoading" stripe>
        <el-table-column prop="rank" label="排名" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.rank <= 3" :type="row.rank === 1 ? 'danger' : row.rank === 2 ? 'warning' : 'info'">
              {{ row.rank }}
            </el-tag>
            <span v-else>{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="姓名" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            <span style="font-weight: bold;">{{ row.score }}</span>
            <span style="color: #909399; margin-left: 4px;">/ {{ row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="isPassed" label="是否通过" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPassed === 1 ? 'success' : 'danger'">
              {{ row.isPassed === 1 ? '通过' : '未通过' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getExamList } from '@/api/exam'
import { getRanking, getClassStatistics } from '@/api/statistics'

const loading = ref(false)
const rankingLoading = ref(false)
const examList = ref([])
const ranking = ref([])
const statistics = ref({})

const queryForm = reactive({
  examId: null
})

const fetchExamList = async () => {
  loading.value = true
  try {
    const res = await getExamList({ pageNum: 1, pageSize: 100 })
    if (res.code === 200) {
      examList.value = res.data?.records || []
    }
  } finally {
    loading.value = false
  }
}

const handleQuery = async () => {
  if (!queryForm.examId) {
    return
  }
  
  rankingLoading.value = true
  try {
    const [rankingRes, statsRes] = await Promise.all([
      getRanking(queryForm.examId),
      getClassStatistics({ examId: queryForm.examId })
    ])
    
    if (rankingRes.code === 200) {
      ranking.value = rankingRes.data?.ranking || []
    }
    
    if (statsRes.code === 200) {
      statistics.value = statsRes.data || {}
    }
  } finally {
    rankingLoading.value = false
  }
}

onMounted(() => {
  fetchExamList()
})
</script>
