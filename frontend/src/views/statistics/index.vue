<template>
  <div>
    <h2 style="margin-bottom: 20px; color: var(--text-color);">成绩统计</h2>
    
    <div class="card-container mb-20">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="班级统计" name="class">
          <el-form :inline="true" :model="classQueryForm">
            <el-form-item label="考试">
              <el-select v-model="classQueryForm.examId" placeholder="请选择考试" clearable style="width: 300px;">
                <el-option v-for="exam in examList" :key="exam.id" :label="exam.name" :value="exam.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-select v-model="classDays" @change="loadClassTrend">
                <el-option label="最近7天" :value="7" />
                <el-option label="最近30天" :value="30" />
                <el-option label="最近90天" :value="90" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleClassQuery">查询</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="个人趋势" name="personal">
          <el-form :inline="true">
            <el-form-item label="时间范围">
              <el-select v-model="personalDays" @change="loadPersonalTrend">
                <el-option label="最近7天" :value="7" />
                <el-option label="最近30天" :value="30" />
                <el-option label="最近90天" :value="90" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="试卷分析" name="analysis">
          <el-form :inline="true">
            <el-form-item label="考试">
              <el-select v-model="analysisExamId" placeholder="请选择考试" clearable style="width: 300px;">
                <el-option v-for="exam in examList" :key="exam.id" :label="exam.name" :value="exam.id" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadExamAnalysis">分析</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <div v-if="activeTab === 'class'">
      <div v-if="classQueryForm.examId" class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">考试基本统计</h3>
        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="6">
            <div class="stat-card blue">
              <div class="stat-value">{{ classStatistics.totalCount || 0 }}</div>
              <div class="stat-label">参考人数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card green">
              <div class="stat-value">{{ classStatistics.avgScore || 0 }}%</div>
              <div class="stat-label">平均分率</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ classStatistics.maxScore || 0 }} / {{ classStatistics.minScore || 0 }}</div>
              <div class="stat-label">最高分 / 最低分</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card orange">
              <div class="stat-value">{{ classStatistics.passRate || 0 }}%</div>
              <div class="stat-label">及格率</div>
            </div>
          </el-col>
        </el-row>
        
        <el-divider />
        
        <h3 style="margin-bottom: 16px;">分数段分布</h3>
        <div v-if="Object.keys(classStatistics.scoreSegments || {}).length > 0">
          <el-row :gutter="10">
            <el-col v-for="(count, segment) in classStatistics.scoreSegments" :key="segment" :span="4">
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
      </div>
      
      <div class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">班级成绩趋势</h3>
        <div ref="classTrendChart" style="height: 400px;"></div>
      </div>
      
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
    
    <div v-if="activeTab === 'personal'">
      <div class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">个人成绩趋势</h3>
        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #409eff;">
                  {{ personalStatistics.totalExams || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  参加考试数
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #67c23a;">
                  {{ personalStatistics.avgScore || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  平均分
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #e6a23c;">
                  {{ personalStatistics.maxScore || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  最高分
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #f56c6c;">
                  {{ personalStatistics.minScore || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  最低分
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <div ref="personalTrendChart" style="height: 400px;"></div>
      </div>
      
      <div class="card-container">
        <h3 style="margin-bottom: 16px;">考试记录列表</h3>
        <el-table :data="personalTrendData" v-loading="personalLoading" stripe>
          <el-table-column prop="examName" label="考试名称" />
          <el-table-column prop="date" label="考试日期" width="120" />
          <el-table-column prop="score" label="得分" width="80">
            <template #default="{ row }">
              <span style="font-weight: bold;">{{ row.score }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalScore" label="总分" width="80" />
          <el-table-column prop="scoreRate" label="得分率" width="100">
            <template #default="{ row }">
              <el-progress 
                :percentage="Math.round(row.scoreRate)" 
                :color="row.scoreRate >= 60 ? '#67c23a' : '#f56c6c'"
                :stroke-width="10"
              />
            </template>
          </el-table-column>
          <el-table-column prop="isPassed" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.isPassed === 1 ? 'success' : 'danger'" size="small">
                {{ row.isPassed === 1 ? '通过' : '未通过' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    
    <div v-if="activeTab === 'analysis'">
      <div v-if="examAnalysisData.exam" class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">{{ examAnalysisData.exam.name }} - 试卷分析</h3>
        
        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #409eff;">
                  {{ examAnalysisData.totalParticipants || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  参考人数
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #67c23a;">
                  {{ examAnalysisData.overallCorrectRate || 0 }}%
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  整体正确率
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #f56c6c;">
                  {{ examAnalysisData.difficultQuestions?.length || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  难题数(正确率<40%)
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="text-center">
                <div style="font-size: 24px; font-weight: bold; color: #e6a23c;">
                  {{ examAnalysisData.easyQuestions?.length || 0 }}
                </div>
                <div style="margin-top: 8px; color: #909399;">
                  易题数(正确率>80%)
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <div v-if="examAnalysisData.questionAnalyses?.length > 0" class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">题目正确率分布</h3>
        <div ref="questionCorrectChart" style="height: 350px;"></div>
      </div>
      
      <div v-if="examAnalysisData.difficultySummary?.typeAvgCorrectRate" class="card-container mb-20">
        <h3 style="margin-bottom: 16px;">各题型正确率</h3>
        <div ref="typeCorrectChart" style="height: 350px;"></div>
      </div>
      
      <div v-if="examAnalysisData.questionAnalyses?.length > 0" class="card-container">
        <h3 style="margin-bottom: 16px;">题目详细分析</h3>
        <el-table :data="examAnalysisData.questionAnalyses" v-loading="analysisLoading" stripe>
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="question.title" label="题目内容" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.question">{{ row.question.title }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="question.type" label="题型" width="100">
            <template #default="{ row }">
              {{ getQuestionTypeName(row.question?.type) }}
            </template>
          </el-table-column>
          <el-table-column prop="question.difficulty" label="难度" width="80">
            <template #default="{ row }">
              <el-tag :type="getDifficultyTagType(row.question?.difficulty)" size="small">
                {{ getDifficultyName(row.question?.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalCount" label="答题人数" width="100" />
          <el-table-column prop="correctCount" label="正确人数" width="100" />
          <el-table-column prop="correctRate" label="正确率" width="150">
            <template #default="{ row }">
              <el-progress 
                :percentage="Math.round(row.correctRate)" 
                :color="getCorrectRateColor(row.correctRate)"
                :stroke-width="10"
              />
            </template>
          </el-table-column>
          <el-table-column prop="avgScore" label="平均得分" width="100">
            <template #default="{ row }">
              <span style="font-weight: bold;">{{ row.avgScore }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <el-empty v-else-if="analysisExamId && !examAnalysisData.exam" description="暂无分析数据" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getExamList } from '@/api/exam'
import { 
  getRanking, 
  getClassStatistics, 
  getPersonalScoreTrend, 
  getClassScoreTrend,
  getExamAnalysis
} from '@/api/statistics'

const loading = ref(false)
const rankingLoading = ref(false)
const personalLoading = ref(false)
const analysisLoading = ref(false)
const examList = ref([])
const ranking = ref([])
const classStatistics = ref({})
const personalStatistics = ref({})
const personalTrendData = ref([])
const examAnalysisData = ref({})

const activeTab = ref('class')
const classDays = ref(30)
const personalDays = ref(30)
const analysisExamId = ref(null)

const classQueryForm = reactive({
  examId: null
})

const classTrendChart = ref(null)
const personalTrendChart = ref(null)
const questionCorrectChart = ref(null)
const typeCorrectChart = ref(null)

let classTrendChartInstance = null
let personalTrendChartInstance = null
let questionCorrectChartInstance = null
let typeCorrectChartInstance = null

const getQuestionTypeName = (type) => {
  const types = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题', 5: '简答题', 6: '论述题' }
  return types[type] || '未知'
}

const getDifficultyName = (difficulty) => {
  const diffs = { 1: '简单', 2: '中等', 3: '困难' }
  return diffs[difficulty] || '未知'
}

const getDifficultyTagType = (difficulty) => {
  const types = { 1: 'success', 2: 'warning', 3: 'danger' }
  return types[difficulty] || 'info'
}

const getCorrectRateColor = (rate) => {
  if (rate >= 80) return '#67c23a'
  if (rate >= 60) return '#e6a23c'
  if (rate >= 40) return '#f56c6c'
  return '#ff4d4f'
}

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

const handleClassQuery = async () => {
  if (!classQueryForm.examId) {
    ElMessage.warning('请选择考试')
    return
  }
  
  rankingLoading.value = true
  try {
    const [rankingRes, statsRes] = await Promise.all([
      getRanking(classQueryForm.examId),
      getClassStatistics({ examId: classQueryForm.examId })
    ])
    
    if (rankingRes.code === 200) {
      ranking.value = rankingRes.data?.ranking || []
    }
    
    if (statsRes.code === 200) {
      classStatistics.value = statsRes.data || {}
    }
  } finally {
    rankingLoading.value = false
  }
  
  loadClassTrend()
}

const loadClassTrend = async () => {
  try {
    const res = await getClassScoreTrend({ days: classDays.value })
    if (res.code === 200) {
      const data = res.data?.trendData || []
      renderClassTrendChart(data)
    }
  } catch (error) {
    console.error('加载班级趋势失败:', error)
  }
}

const loadPersonalTrend = async () => {
  personalLoading.value = true
  try {
    const res = await getPersonalScoreTrend(personalDays.value)
    if (res.code === 200) {
      personalStatistics.value = {
        totalExams: res.data?.totalExams || 0,
        avgScore: res.data?.avgScore || 0,
        maxScore: res.data?.maxScore || 0,
        minScore: res.data?.minScore || 0
      }
      personalTrendData.value = res.data?.trendData || []
      renderPersonalTrendChart(personalTrendData.value)
    }
  } finally {
    personalLoading.value = false
  }
}

const loadExamAnalysis = async () => {
  if (!analysisExamId.value) {
    ElMessage.warning('请选择考试')
    return
  }
  
  analysisLoading.value = true
  try {
    const res = await getExamAnalysis(analysisExamId.value)
    if (res.code === 200) {
      examAnalysisData.value = res.data || {}
      
      await nextTick()
      if (examAnalysisData.value.questionAnalyses?.length > 0) {
        renderQuestionCorrectChart(examAnalysisData.value.questionAnalyses)
        renderTypeCorrectChart(examAnalysisData.value.difficultySummary?.typeAvgCorrectRate)
      }
    }
  } finally {
    analysisLoading.value = false
  }
}

const renderClassTrendChart = (data) => {
  if (!classTrendChart.value) return
  
  nextTick(() => {
    if (!classTrendChartInstance) {
      classTrendChartInstance = echarts.init(classTrendChart.value)
    }
    
    const dates = data.map(item => item.date)
    const avgScores = data.map(item => item.avgScore)
    const passRates = data.map(item => item.passRate)
    
    const option = {
      title: {
        text: '班级成绩趋势',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['平均分', '及格率(%)'],
        top: 30
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: 80,
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates
      },
      yAxis: [
        {
          type: 'value',
          name: '分数',
          position: 'left'
        },
        {
          type: 'value',
          name: '及格率(%)',
          position: 'right',
          min: 0,
          max: 100
        }
      ],
      series: [
        {
          name: '平均分',
          type: 'line',
          smooth: true,
          data: avgScores,
          itemStyle: {
            color: '#409eff'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ])
          }
        },
        {
          name: '及格率(%)',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: passRates,
          itemStyle: {
            color: '#67c23a'
          }
        }
      ]
    }
    
    classTrendChartInstance.setOption(option)
  })
}

const renderPersonalTrendChart = (data) => {
  if (!personalTrendChart.value) return
  
  nextTick(() => {
    if (!personalTrendChartInstance) {
      personalTrendChartInstance = echarts.init(personalTrendChart.value)
    }
    
    const dates = data.map(item => item.date)
    const scores = data.map(item => item.score)
    const scoreRates = data.map(item => item.scoreRate)
    
    const option = {
      title: {
        text: '个人成绩趋势',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['得分', '得分率(%)'],
        top: 30
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: 80,
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates
      },
      yAxis: [
        {
          type: 'value',
          name: '分数',
          position: 'left'
        },
        {
          type: 'value',
          name: '得分率(%)',
          position: 'right',
          min: 0,
          max: 100
        }
      ],
      series: [
        {
          name: '得分',
          type: 'line',
          smooth: true,
          data: scores,
          itemStyle: {
            color: '#409eff'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ])
          },
          markPoint: {
            data: [
              { type: 'max', name: '最高分' },
              { type: 'min', name: '最低分' }
            ]
          },
          markLine: {
            data: [
              { type: 'average', name: '平均分' }
            ]
          }
        },
        {
          name: '得分率(%)',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: scoreRates,
          itemStyle: {
            color: '#67c23a'
          }
        }
      ]
    }
    
    personalTrendChartInstance.setOption(option)
  })
}

const renderQuestionCorrectChart = (data) => {
  if (!questionCorrectChart.value) return
  
  nextTick(() => {
    if (!questionCorrectChartInstance) {
      questionCorrectChartInstance = echarts.init(questionCorrectChart.value)
    }
    
    const questionNames = data.map((item, index) => `第${index + 1}题`)
    const correctRates = data.map(item => item.correctRate)
    
    const option = {
      title: {
        text: '题目正确率分布',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: 60,
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: questionNames,
        axisLabel: {
          interval: 0,
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '正确率(%)',
        min: 0,
        max: 100
      },
      series: [
        {
          name: '正确率',
          type: 'bar',
          data: correctRates,
          itemStyle: {
            color: params => {
              const value = params.value
              if (value >= 80) return '#67c23a'
              if (value >= 60) return '#e6a23c'
              if (value >= 40) return '#f56c6c'
              return '#ff4d4f'
            }
          },
          label: {
            show: true,
            position: 'top',
            formatter: '{c}%'
          },
          markLine: {
            data: [
              { yAxis: 60, name: '及格线' }
            ],
            lineStyle: {
              color: '#e6a23c',
              type: 'dashed'
            }
          }
        }
      ]
    }
    
    questionCorrectChartInstance.setOption(option)
  })
}

const renderTypeCorrectChart = (typeData) => {
  if (!typeCorrectChart.value || !typeData) return
  
  nextTick(() => {
    if (!typeCorrectChartInstance) {
      typeCorrectChartInstance = echarts.init(typeCorrectChart.value)
    }
    
    const typeNames = Object.keys(typeData)
    const correctRates = Object.values(typeData)
    
    const option = {
      title: {
        text: '各题型正确率对比',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}%'
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'middle'
      },
      series: [
        {
          name: '正确率',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}: {c}%'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          data: typeNames.map((name, index) => ({
            name,
            value: correctRates[index]
          }))
        }
      ]
    }
    
    typeCorrectChartInstance.setOption(option)
  })
}

const handleResize = () => {
  classTrendChartInstance?.resize()
  personalTrendChartInstance?.resize()
  questionCorrectChartInstance?.resize()
  typeCorrectChartInstance?.resize()
}

window.addEventListener('resize', handleResize)

onMounted(() => {
  fetchExamList()
})
</script>
