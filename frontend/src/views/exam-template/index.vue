<template>
  <div>
    <div class="flex-between mb-20">
      <h2 style="color: #303133;">试卷模板</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增模板
      </el-button>
    </div>
    
    <div class="card-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="模板名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="passScore" label="及格分" width="80" />
        <el-table-column prop="creatorName" label="创建者" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="模板名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入模板名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="1" :max="500" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试时长(分钟)" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="480" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="及格分数" prop="passScore">
              <el-input-number v-model="form.passScore" :min="0" :max="form.totalScore" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
        
        <el-divider content-position="left">组卷规则</el-divider>
        
        <div v-for="(rule, index) in rules" :key="index" class="rule-item-container">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
            <span style="font-weight: 600;">规则 {{ index + 1 }}</span>
            <el-button type="danger" link @click="rules.splice(index, 1)" v-if="rules.length > 1">
              删除
            </el-button>
          </div>
          <el-row :gutter="15">
            <el-col :span="6">
              <el-form-item label="题型" class="rule-form-item">
                <el-select v-model="rule.questionType" placeholder="选择题型" clearable style="width: 100%;">
                  <el-option label="单选题" :value="1" />
                  <el-option label="多选题" :value="2" />
                  <el-option label="判断题" :value="3" />
                  <el-option label="填空题" :value="4" />
                  <el-option label="简答题" :value="5" />
                  <el-option label="论述题" :value="6" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item label="难度" class="rule-form-item">
                <el-select v-model="rule.difficulty" placeholder="选择难度" clearable style="width: 100%;">
                  <el-option label="简单" :value="1" />
                  <el-option label="中等" :value="2" />
                  <el-option label="困难" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="题目数量" class="rule-form-item">
                <el-input-number v-model="rule.count" :min="1" :max="100" controls-position="right" class="rule-input-number" />
              </el-form-item>
            </el-col>
            <el-col :span="7">
              <el-form-item label="每题分数" class="rule-form-item">
                <el-input-number v-model="rule.scorePerQuestion" :min="1" :max="100" controls-position="right" class="rule-input-number" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        
        <el-button type="primary" link @click="addRule">
          <el-icon><Plus /></el-icon>
          添加规则
        </el-button>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamTemplateList, addExamTemplate, updateExamTemplate, deleteExamTemplate } from '@/api/exam'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)

const isEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑模板' : '新增模板')

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  description: '',
  totalScore: 100,
  duration: 60,
  passScore: 60
})

const rules = ref([
  { categoryId: null, questionType: null, difficulty: null, count: 10, scorePerQuestion: 10 }
])

const rulesFromAPI = { rules: [] }

const ruleConfig = ref('')

const addRule = () => {
  rules.value.push({
    categoryId: null,
    questionType: null,
    difficulty: null,
    count: 5,
    scorePerQuestion: 10
  })
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamTemplateList({
      pageNum: queryForm.pageNum,
      pageSize: queryForm.pageSize,
      keyword: queryForm.keyword
    })
    if (res.code === 200) {
      tableData.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.description = ''
  form.totalScore = 100
  form.duration = 60
  form.passScore = 60
  rules.value = [
    { categoryId: null, questionType: null, difficulty: null, count: 10, scorePerQuestion: 10 }
  ]
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.description = row.description
  form.totalScore = row.totalScore
  form.duration = row.duration
  form.passScore = row.passScore
  
  if (row.ruleConfig) {
    try {
      const parsedRules = JSON.parse(row.ruleConfig)
      rules.value = Array.isArray(parsedRules) ? parsedRules : [parsedRules]
    } catch {
      rules.value = [
        { categoryId: null, questionType: null, difficulty: null, count: 10, scorePerQuestion: 10 }
      ]
    }
  }
  
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该模板吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await deleteExamTemplate(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    }
  })
}

const handleSubmit = async () => {
  submitLoading.value = true
  try {
    const data = {
      ...form,
      rules: rules.value
    }
    
    const res = isEdit.value
      ? await updateExamTemplate(data)
      : await addExamTemplate(data)
    
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      dialogVisible.value = false
      fetchData()
    }
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
