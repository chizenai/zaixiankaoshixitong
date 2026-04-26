<template>
  <div>
    <div class="flex-between mb-20">
      <h2 style="color: #303133;">考试管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增考试
      </el-button>
    </div>
    
    <div class="card-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="考试名称" />
        <el-table-column prop="templateId" label="关联模板" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.templateId" type="info">模板 #{{ row.templateId }}</el-tag>
            <span v-else style="color: #909399;">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(分)" width="100" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)" v-if="row.status === 0">编辑</el-button>
            <el-button type="success" link @click="handlePublish(row)" v-if="row.status === 0">发布</el-button>
            <el-button type="primary" link @click="handleViewQuestions(row)">查看题目</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="row.status === 0">删除</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入考试名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联模板">
              <el-select v-model="form.templateId" placeholder="选择试卷模板" clearable style="width: 100%;">
                <el-option v-for="t in templateList" :key="t.id" :label="t.name" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="考试时长" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="480" style="width: 100%;" />
              <span style="margin-left: 8px; color: #909399;">分钟</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="1" :max="500" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="及格分" prop="passScore">
              <el-input-number v-model="form.passScore" :min="0" :max="form.totalScore" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入考试描述" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="questionsDialogVisible" title="考试题目" width="800px">
      <el-table :data="examQuestions" v-loading="questionsLoading" stripe>
        <el-table-column prop="questionOrder" label="序号" width="80" />
        <el-table-column prop="questionId" label="题目ID" width="100" />
        <el-table-column prop="score" label="分数" width="80" />
      </el-table>
      <el-empty v-if="examQuestions.length === 0" description="暂无题目" />
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamList, createExam, createExamFromTemplate, updateExam, publishExam, deleteExam, getExamQuestions, getExamTemplateList } from '@/api/exam'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const questionsLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const questionsDialogVisible = ref(false)
const formRef = ref(null)
const templateList = ref([])
const examQuestions = ref([])

const isEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑考试' : '新增考试')

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const form = reactive({
  id: null,
  name: '',
  templateId: null,
  description: '',
  startTime: null,
  endTime: null,
  duration: 60,
  totalScore: 100,
  passScore: 60,
  type: 2
})

const rules = {
  name: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }],
  totalScore: [{ required: true, message: '请输入总分', trigger: 'blur' }],
  passScore: [{ required: true, message: '请输入及格分', trigger: 'blur' }]
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning' }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = { 0: '未发布', 1: '已发布', 2: '已结束' }
  return labels[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamList({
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

const fetchTemplateList = async () => {
  try {
    const res = await getExamTemplateList({ pageNum: 1, pageSize: 100 })
    if (res.code === 200) {
      templateList.value = res.data?.records || []
    }
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.templateId = null
  form.description = ''
  form.startTime = null
  form.endTime = null
  form.duration = 60
  form.totalScore = 100
  form.passScore = 60
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.templateId = row.templateId
  form.description = row.description
  form.startTime = row.startTime ? dayjs(row.startTime).toDate() : null
  form.endTime = row.endTime ? dayjs(row.endTime).toDate() : null
  form.duration = row.duration
  form.totalScore = row.totalScore
  form.passScore = row.passScore
  dialogVisible.value = true
}

const handlePublish = (row) => {
  ElMessageBox.confirm('确定要发布该考试吗？发布后学生可以参加考试。', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await publishExam(row.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      fetchData()
    }
  })
}

const handleViewQuestions = async (row) => {
  questionsLoading.value = true
  questionsDialogVisible.value = true
  try {
    const res = await getExamQuestions(row.id)
    if (res.code === 200) {
      examQuestions.value = res.data || []
    }
  } finally {
    questionsLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该考试吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await deleteExam(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    }
  })
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  submitLoading.value = true
  try {
    const data = {
      ...form,
      startTime: form.startTime ? dayjs(form.startTime).format('YYYY-MM-DD HH:mm:ss') : null,
      endTime: form.endTime ? dayjs(form.endTime).format('YYYY-MM-DD HH:mm:ss') : null
    }
    
    let res
    if (isEdit.value) {
      res = await updateExam(data)
    } else {
      if (form.templateId) {
        res = await createExamFromTemplate(form.templateId, data)
      } else {
        res = await createExam(data)
      }
    }
    
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchTemplateList()
})
</script>
