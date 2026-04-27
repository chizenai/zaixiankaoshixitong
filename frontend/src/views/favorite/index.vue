<template>
  <div>
    <div class="flex-between mb-20">
      <h2 style="color: var(--text-color);">我的收藏</h2>
      <div class="header-actions">
        <el-button v-if="selectedIds.length > 0" type="danger" @click="handleBatchRemove">
          <el-icon><Delete /></el-icon>
          批量取消收藏
        </el-button>
      </div>
    </div>
    
    <div class="card-container">
      <el-table 
        :data="tableData" 
        v-loading="loading" 
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="question.categoryName" label="分类" width="120">
          <template #default="{ row }">
            {{ row.question?.categoryName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="question.type" label="题型" width="100">
          <template #default="{ row }">
            {{ getQuestionTypeName(row.question?.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="question.title" label="题目内容" show-overflow-tooltip>
          <template #default="{ row }">
            <div>
              <span>{{ row.question?.title || '-' }}</span>
              <el-tag v-if="row.question?.titleImage" type="info" size="small" style="margin-left: 8px;">
                <el-icon><Picture /></el-icon>
                有图
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="question.difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTagType(row.question?.difficulty)">
              {{ getDifficultyName(row.question?.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="question.knowledgePoint" label="知识点" width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.question?.knowledgePoint || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="danger" link @click="handleRemove(row)">取消收藏</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </div>
    
    <el-dialog v-model="viewDialogVisible" title="题目详情" width="700px">
      <div v-if="currentQuestion" class="question-detail">
        <div class="detail-item">
          <span class="detail-label">分类：</span>
          <span>{{ currentQuestion.categoryName || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">题型：</span>
          <el-tag :type="getDifficultyTagType(currentQuestion.difficulty)">
            {{ getQuestionTypeName(currentQuestion.type) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="detail-label">难度：</span>
          <el-tag :type="getDifficultyTagType(currentQuestion.difficulty)">
            {{ getDifficultyName(currentQuestion.difficulty) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="detail-label">知识点：</span>
          <span>{{ currentQuestion.knowledgePoint || '-' }}</span>
        </div>
        
        <el-divider />
        
        <div class="detail-section">
          <div class="detail-label">题目内容：</div>
          <div class="detail-content">{{ currentQuestion.title }}</div>
          <el-image v-if="currentQuestion.titleImage" :src="currentQuestion.titleImage" fit="contain" style="max-width: 100%; margin-top: 10px;" />
        </div>
        
        <template v-if="currentQuestion.type === 1 || currentQuestion.type === 2">
          <div class="detail-section">
            <div class="detail-label">选项：</div>
            <div class="option-list">
              <div v-for="(opt, index) in parsedOptions" :key="index" class="option-item">
                <span class="option-label">{{ opt.label }}. </span>
                <span>{{ opt.content }}</span>
                <el-image v-if="opt.image" :src="opt.image" fit="contain" style="max-width: 100px; margin-left: 10px;" />
              </div>
            </div>
          </div>
        </template>
        
        <div class="detail-section">
          <div class="detail-label">答案：</div>
          <div class="detail-content answer-content">{{ currentQuestion.answer }}</div>
          <el-image v-if="currentQuestion.answerImage" :src="currentQuestion.answerImage" fit="contain" style="max-width: 100%; margin-top: 10px;" />
        </div>
        
        <div v-if="currentQuestion.analysis" class="detail-section">
          <div class="detail-label">解析：</div>
          <div class="detail-content">{{ currentQuestion.analysis }}</div>
          <el-image v-if="currentQuestion.analysisImage" :src="currentQuestion.analysisImage" fit="contain" style="max-width: 100%; margin-top: 10px;" />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavoriteList, removeFavorite, batchRemoveFavorite } from '@/api/favorite'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const viewDialogVisible = ref(false)
const currentQuestion = ref(null)

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10
})

const parsedOptions = computed(() => {
  if (!currentQuestion.value?.options) return []
  try {
    return JSON.parse(currentQuestion.value.options)
  } catch {
    return []
  }
})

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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getFavoriteList(queryForm)
    if (res.code === 200) {
      tableData.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  fetchData()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleView = (row) => {
  currentQuestion.value = row.question
  viewDialogVisible.value = true
}

const handleRemove = (row) => {
  ElMessageBox.confirm('确定要取消收藏该题目吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await removeFavorite(row.id)
    if (res.code === 200) {
      ElMessage.success('取消收藏成功')
      fetchData()
    }
  })
}

const handleBatchRemove = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要取消收藏的题目')
    return
  }
  
  ElMessageBox.confirm(`确定要取消收藏选中的 ${selectedIds.value.length} 道题目吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await batchRemoveFavorite(selectedIds.value)
    if (res.code === 200) {
      ElMessage.success('取消收藏成功')
      selectedIds.value = []
      fetchData()
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  gap: 10px;
}

.question-detail {
  padding: 10px 0;
}

.detail-item {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-label {
  font-weight: bold;
  color: #606266;
  min-width: 80px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-content {
  margin-top: 8px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  white-space: pre-wrap;
  line-height: 1.6;
}

.answer-content {
  background: #f0f9eb;
  color: #67c23a;
}

.option-list {
  margin-top: 8px;
}

.option-item {
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
  display: flex;
  align-items: flex-start;
}

.option-label {
  font-weight: bold;
  color: #409eff;
}
</style>
