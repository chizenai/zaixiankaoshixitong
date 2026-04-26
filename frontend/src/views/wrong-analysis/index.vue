<template>
  <div>
    <h2 style="margin-bottom: 20px; color: #303133;">错题分析</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-value">{{ analysis.totalWrong || 0 }}</div>
          <div class="stat-label">错题总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-value">{{ analysis.masteredCount || 0 }}</div>
          <div class="stat-label">已掌握</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ unmasteredCount }}</div>
          <div class="stat-label">待复习</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-value">{{ weakPoints.length }}</div>
          <div class="stat-label">薄弱知识点</div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card-container">
          <h3 style="margin-bottom: 16px;">题型分布</h3>
          <div v-if="Object.keys(analysis.typeDistribution || {}).length > 0">
            <el-table :data="typeDistributionList" stripe>
              <el-table-column prop="type" label="题型" />
              <el-table-column prop="count" label="错题数量">
                <template #default="{ row }">
                  <el-progress :percentage="getPercentage(row.count, analysis.totalWrong)" :status="getStatus(row.count)">
                    <span style="font-size: 14px;">{{ row.count }}题</span>
                  </el-progress>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="暂无错题数据" />
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="card-container">
          <h3 style="margin-bottom: 16px;">难度分布</h3>
          <div v-if="Object.keys(analysis.difficultyDistribution || {}).length > 0">
            <el-table :data="difficultyDistributionList" stripe>
              <el-table-column prop="difficulty" label="难度" />
              <el-table-column prop="count" label="错题数量">
                <template #default="{ row }">
                  <el-tag :type="row.difficulty === '简单' ? 'success' : row.difficulty === '中等' ? 'warning' : 'danger'">
                    {{ row.count }}题
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="暂无错题数据" />
        </div>
      </el-col>
    </el-row>
    
    <el-divider />
    
    <div class="card-container">
      <h3 style="margin-bottom: 16px;">
        <el-icon style="margin-right: 8px;"><Warning /></el-icon>
        薄弱知识点分析
      </h3>
      <div v-if="weakPoints.length > 0">
        <el-row :gutter="20">
          <el-col v-for="(item, index) in weakPoints" :key="index" :span="8">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 12px; color: #909399; margin-bottom: 8px;">
                  薄弱知识点 TOP{{ index + 1 }}
                </div>
                <div style="font-size: 16px; font-weight: bold; color: #303133; margin-bottom: 8px;">
                  {{ item.knowledgePoint }}
                </div>
                <div>
                  <el-tag type="danger">
                    错误 {{ item.wrongCount }} 次
                  </el-tag>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <el-empty v-else description="暂无薄弱知识点分析" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getWrongAnalysis } from '@/api/statistics'

const analysis = ref({})

const unmasteredCount = computed(() => {
  return (analysis.value.totalWrong || 0) - (analysis.value.masteredCount || 0)
})

const weakPoints = computed(() => {
  return analysis.value.weakKnowledgePoints || []
})

const typeDistributionList = computed(() => {
  const dist = analysis.value.typeDistribution || {}
  return Object.keys(dist).map(key => ({
    type: key,
    count: dist[key]
  }))
})

const difficultyDistributionList = computed(() => {
  const dist = analysis.value.difficultyDistribution || {}
  return Object.keys(dist).map(key => ({
    difficulty: key,
    count: dist[key]
  }))
})

const getPercentage = (count, total) => {
  if (total === 0) return 0
  return Math.round((count / total) * 100)
}

const getStatus = (count) => {
  if (count > 10) return 'exception'
  if (count > 5) return 'warning'
  return 'success'
}

const fetchData = async () => {
  try {
    const res = await getWrongAnalysis()
    if (res.code === 200) {
      analysis.value = res.data || {}
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchData()
})
</script>
