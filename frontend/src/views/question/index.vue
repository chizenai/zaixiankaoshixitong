<template>
  <div>
    <div class="flex-between mb-20">
      <h2 style="color: #303133;">题库管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增题目
      </el-button>
    </div>
    
    <div class="card-container mb-20">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="分类">
          <el-select v-model="queryForm.categoryId" placeholder="请选择分类" clearable style="width: 150px;">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="queryForm.type" placeholder="请选择题型" clearable style="width: 120px;">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="填空题" :value="4" />
            <el-option label="简答题" :value="5" />
            <el-option label="论述题" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="queryForm.difficulty" placeholder="请选择难度" clearable style="width: 120px;">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="card-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            {{ getQuestionTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTagType(row.difficulty)">
              {{ getDifficultyName(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分数" width="80" />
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
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="questionForm" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="questionForm.categoryId" placeholder="请选择分类" style="width: 100%;">
                <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="题型" prop="type">
              <el-select v-model="questionForm.type" placeholder="请选择题型" style="width: 100%;">
                <el-option label="单选题" :value="1" />
                <el-option label="多选题" :value="2" />
                <el-option label="判断题" :value="3" />
                <el-option label="填空题" :value="4" />
                <el-option label="简答题" :value="5" />
                <el-option label="论述题" :value="6" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="题目内容" prop="title">
          <el-input v-model="questionForm.title" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </el-form-item>
        
        <el-form-item v-if="questionForm.type === 1 || questionForm.type === 2" label="选项">
          <div v-for="(opt, index) in options" :key="index" style="margin-bottom: 10px;">
            <el-input
              v-model="opt.label"
              :placeholder="String.fromCharCode(65 + index) + ' 选项'"
              style="width: 80px; margin-right: 10px;"
            />
            <el-input v-model="opt.content" placeholder="选项内容" style="width: calc(100% - 100px);" />
          </div>
        </el-form-item>
        
        <el-form-item label="答案" prop="answer">
          <el-input v-model="questionForm.answer" type="textarea" :rows="2" placeholder="请输入答案" />
        </el-form-item>
        
        <el-form-item label="解析">
          <el-input v-model="questionForm.analysis" type="textarea" :rows="2" placeholder="请输入解析" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-radio-group v-model="questionForm.difficulty">
                <el-radio :value="1">简单</el-radio>
                <el-radio :value="2">中等</el-radio>
                <el-radio :value="3">困难</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分数" prop="score">
              <el-input-number v-model="questionForm.score" :min="1" :max="100" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="知识点">
          <el-input v-model="questionForm.knowledgePoint" placeholder="请输入知识点" />
        </el-form-item>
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
import { getQuestionList, addQuestion, updateQuestion, deleteQuestion, getCategoryList } from '@/api/question'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const isEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑题目' : '新增题目')

const queryForm = reactive({
  categoryId: null,
  type: null,
  difficulty: null,
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

const questionForm = reactive({
  id: null,
  categoryId: null,
  type: 1,
  title: '',
  options: '',
  answer: '',
  analysis: '',
  difficulty: 1,
  knowledgePoint: '',
  score: 1
})

const options = ref([
  { label: 'A', content: '' },
  { label: 'B', content: '' },
  { label: 'C', content: '' },
  { label: 'D', content: '' }
])

const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  title: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  score: [{ required: true, message: '请输入分数', trigger: 'blur' }]
}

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

const fetchCategoryList = async () => {
  const res = await getCategoryList()
  if (res.code === 200) {
    categoryList.value = res.data || []
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { ...queryForm }
    if (params.type === undefined || params.type === null) {
      delete params.type
    }
    if (params.difficulty === undefined || params.difficulty === null) {
      delete params.difficulty
    }
    if (params.categoryId === undefined || params.categoryId === null) {
      delete params.categoryId
    }
    const res = await getQuestionList(params)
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

const handleReset = () => {
  Object.assign(queryForm, {
    categoryId: null,
    type: null,
    difficulty: null,
    keyword: '',
    pageNum: 1,
    pageSize: 10
  })
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(questionForm, {
    id: null,
    categoryId: null,
    type: 1,
    title: '',
    options: '',
    answer: '',
    analysis: '',
    difficulty: 1,
    knowledgePoint: '',
    score: 1
  })
  options.value = [
    { label: 'A', content: '' },
    { label: 'B', content: '' },
    { label: 'C', content: '' },
    { label: 'D', content: '' }
  ]
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(questionForm, row)
  
  if (row.options) {
    try {
      options.value = JSON.parse(row.options)
    } catch {
      options.value = [
        { label: 'A', content: '' },
        { label: 'B', content: '' },
        { label: 'C', content: '' },
        { label: 'D', content: '' }
      ]
    }
  }
  
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该题目吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await deleteQuestion(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    }
  })
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  if (questionForm.type === 1 || questionForm.type === 2) {
    questionForm.options = JSON.stringify(options.value.filter(opt => opt.content.trim()))
  } else {
    questionForm.options = ''
  }
  
  submitLoading.value = true
  try {
    const res = isEdit.value 
      ? await updateQuestion(questionForm)
      : await addQuestion(questionForm)
    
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
  fetchCategoryList()
  fetchData()
})
</script>
