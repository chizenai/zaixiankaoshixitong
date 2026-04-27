<template>
  <div>
    <div class="flex-between mb-20">
      <h2 style="color: var(--text-color);">题库管理</h2>
      <div class="header-actions">
        <el-dropdown @command="handleImportCommand" trigger="click">
          <el-button type="success">
            <el-icon><Upload /></el-icon>
            导入
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="excel">
                <el-icon><Document /></el-icon>
                <span style="margin-left: 8px;">导入Excel</span>
              </el-dropdown-item>
              <el-dropdown-item command="word">
                <el-icon><EditPen /></el-icon>
                <span style="margin-left: 8px;">导入Word</span>
              </el-dropdown-item>
              <el-dropdown-item command="template" divided>
                <el-icon><Download /></el-icon>
                <span style="margin-left: 8px;">下载模板</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <el-button @click="handleExportAll">
          <el-icon><Download /></el-icon>
          导出全部
        </el-button>
        
        <template v-if="selectedIds.length > 0">
          <el-button type="warning" @click="handleExportSelected">
            <el-icon><Download /></el-icon>
            导出选中 ({{ selectedIds.length }})
          </el-button>
          
          <el-button type="info" @click="handleBatchUpdateCategory">
            <el-icon><Menu /></el-icon>
            修改分类
          </el-button>
          
          <el-button type="danger" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </template>
        
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增题目
        </el-button>
      </div>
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
      <el-table 
        :data="tableData" 
        v-loading="loading" 
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            {{ getQuestionTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="题目内容" show-overflow-tooltip>
          <template #default="{ row }">
            <div>
              <span>{{ row.title }}</span>
              <el-tag v-if="row.titleImage" type="info" size="small" style="margin-left: 8px;">
                <el-icon><Picture /></el-icon>
                有图
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTagType(row.difficulty)">
              {{ getDifficultyName(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分数" width="80" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button 
              :type="favoriteMap.get(row.id) ? 'warning' : 'primary'" 
              link 
              @click="handleToggleFavorite(row)"
            >
              <el-icon><Star /></el-icon>
              {{ favoriteMap.get(row.id) ? '已收藏' : '收藏' }}
            </el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px">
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
        
        <el-form-item label="题目图片">
          <el-upload
            v-model:file-list="titleImageList"
            action="/api/upload/image"
            list-type="picture-card"
            :limit="1"
            :headers="uploadHeaders"
            :auto-upload="false"
            :on-change="(file) => handleImageSelect(file, 'title')"
            :on-remove="handleTitleImageRemove"
            :on-preview="(file) => handleImageAction(file, 'title')"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 JPG、PNG、GIF 格式，图片将显示在题目内容下方</div>
        </el-form-item>
        
        <el-form-item v-if="questionForm.type === 1 || questionForm.type === 2" label="选项">
          <div v-for="(opt, index) in options" :key="index" class="option-item">
            <el-input
              v-model="opt.label"
              :placeholder="String.fromCharCode(65 + index) + ' 选项'"
              style="width: 80px; margin-right: 10px;"
            />
            <el-input v-model="opt.content" placeholder="选项内容" style="width: calc(100% - 160px);" />
            <el-upload
              v-model:file-list="opt.imageList"
              action="/api/upload/image"
              :limit="1"
              :headers="uploadHeaders"
              :auto-upload="false"
              :on-change="(file) => handleImageSelect(file, 'option', index)"
              :on-remove="() => handleOptionImageRemove(index)"
              :on-preview="(file) => handleImageAction(file, 'option', index)"
              accept="image/*"
              style="width: 60px; margin-left: 10px;"
            >
              <el-button type="primary" link>
                <el-icon><Picture /></el-icon>
                图片
              </el-button>
            </el-upload>
          </div>
        </el-form-item>
        
        <el-form-item label="答案" prop="answer">
          <el-input v-model="questionForm.answer" type="textarea" :rows="2" placeholder="请输入答案" />
        </el-form-item>
        
        <el-form-item label="答案图片">
          <el-upload
            v-model:file-list="answerImageList"
            action="/api/upload/image"
            list-type="picture-card"
            :limit="1"
            :headers="uploadHeaders"
            :auto-upload="false"
            :on-change="(file) => handleImageSelect(file, 'answer')"
            :on-remove="handleAnswerImageRemove"
            :on-preview="(file) => handleImageAction(file, 'answer')"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="解析">
          <el-input v-model="questionForm.analysis" type="textarea" :rows="2" placeholder="请输入解析" />
        </el-form-item>
        
        <el-form-item label="解析图片">
          <el-upload
            v-model:file-list="analysisImageList"
            action="/api/upload/image"
            list-type="picture-card"
            :limit="1"
            :headers="uploadHeaders"
            :auto-upload="false"
            :on-change="(file) => handleImageSelect(file, 'analysis')"
            :on-remove="handleAnalysisImageRemove"
            :on-preview="(file) => handleImageAction(file, 'analysis')"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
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
    
    <el-dialog v-model="importDialogVisible" title="导入题目" width="500px">
      <el-tabs v-model="importType">
        <el-tab-pane label="Excel导入" name="excel">
          <div class="import-info">
            <p>支持格式：.xlsx, .xls</p>
            <p>请先<a href="javascript:void(0)" @click="handleDownloadTemplate">下载模板</a>，按模板格式填写后上传</p>
          </div>
          <el-upload
            ref="excelUploadRef"
            :auto-upload="false"
            :on-change="handleExcelFileChange"
            :limit="1"
            accept=".xlsx,.xls"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">只能上传 xlsx/xls 文件</div>
            </template>
          </el-upload>
        </el-tab-pane>
        
        <el-tab-pane label="Word导入" name="word">
          <div class="import-info">
            <p>支持格式：.docx</p>
            <p>Word文档格式说明：</p>
            <ul>
              <li>每行题目以【单选题】【多选题】等开头</li>
              <li>选项以A、B、C、D开头</li>
              <li>答案以"答案："开头</li>
              <li>解析以"解析："开头</li>
            </ul>
          </div>
          <el-upload
            ref="wordUploadRef"
            :auto-upload="false"
            :on-change="handleWordFileChange"
            :limit="1"
            accept=".docx"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">只能上传 docx 文件</div>
            </template>
          </el-upload>
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="importLoading" @click="handleImport">开始导入</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="importResultVisible" title="导入结果" width="500px">
      <div class="import-result">
        <div class="result-summary">
          <el-statistic title="成功" :value="importResult.successCount" class="success-stat" />
          <el-statistic title="失败" :value="importResult.failCount" class="fail-stat" />
          <el-statistic title="总计" :value="importResult.totalCount" />
        </div>
        
        <el-divider />
        
        <div v-if="importResult.errors && importResult.errors.length > 0">
          <h4>错误详情：</h4>
          <div class="error-list">
            <div v-for="(error, index) in importResult.errors" :key="index" class="error-item">
              {{ error }}
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button type="primary" @click="handleImportResultClose">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="batchCategoryVisible" title="批量修改分类" width="400px">
      <el-form label-width="80px">
        <el-form-item label="选择分类">
          <el-select v-model="batchCategoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchCategoryVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchLoading" @click="handleBatchCategorySubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="previewVisible" title="图片预览" width="80%" center>
      <div class="image-preview-container">
        <img :src="previewImageUrl" alt="预览图片" style="width: 100%; display: block;" />
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleStartCropFromPreview">
          <el-icon><Scissors /></el-icon>
          裁剪图片
        </el-button>
      </template>
    </el-dialog>
    
    <ImageCropper
      v-model="cropperVisible"
      :image-src="cropperImageSrc"
      @crop-success="handleCropSuccess"
    />
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getQuestionList, 
  addQuestion, 
  updateQuestion, 
  deleteQuestion, 
  batchDeleteQuestion,
  batchUpdateCategory,
  getCategoryList,
  importFromExcel,
  importFromWord,
  exportToExcel,
  exportTemplate
} from '@/api/question'
import { toggleFavorite, checkFavorite } from '@/api/favorite'
import { uploadImage } from '@/api/upload'
import ImageCropper from '@/components/ImageCropper/index.vue'

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    Authorization: token ? `Bearer ${token}` : ''
  }
})

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const selectedIds = ref([])

const isEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑题目' : '新增题目')

const importDialogVisible = ref(false)
const importResultVisible = ref(false)
const importLoading = ref(false)
const importType = ref('excel')
const currentFile = ref(null)
const excelUploadRef = ref(null)
const wordUploadRef = ref(null)
const importResult = ref({
  successCount: 0,
  failCount: 0,
  totalCount: 0,
  errors: []
})

const batchCategoryVisible = ref(false)
const batchCategoryId = ref(null)
const batchLoading = ref(false)

const titleImageList = ref([])
const answerImageList = ref([])
const analysisImageList = ref([])

const cropperVisible = ref(false)
const cropperImageSrc = ref('')
const currentCropContext = ref({
  type: '',
  optionIndex: null
})

const previewVisible = ref(false)
const previewImageUrl = ref('')
const currentPreviewContext = ref({
  type: '',
  optionIndex: null
})

const queryForm = reactive({
  categoryId: null,
  type: null,
  difficulty: null,
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

const favoriteMap = reactive(new Map())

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
  score: 1,
  titleImage: '',
  answerImage: '',
  analysisImage: '',
  optionImages: ''
})

const options = ref([
  { label: 'A', content: '', imageList: [], image: '' },
  { label: 'B', content: '', imageList: [], image: '' },
  { label: 'C', content: '', imageList: [], image: '' },
  { label: 'D', content: '', imageList: [], image: '' }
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
      
      for (const item of tableData.value) {
        try {
          const favRes = await checkFavorite(item.id)
          favoriteMap.set(item.id, favRes.data === true)
        } catch {
          favoriteMap.set(item.id, false)
        }
      }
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

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const resetQuestionForm = () => {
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
    score: 1,
    titleImage: '',
    answerImage: '',
    analysisImage: '',
    optionImages: ''
  })
  
  options.value = [
    { label: 'A', content: '', imageList: [], image: '' },
    { label: 'B', content: '', imageList: [], image: '' },
    { label: 'C', content: '', imageList: [], image: '' },
    { label: 'D', content: '', imageList: [], image: '' }
  ]
  
  titleImageList.value = []
  answerImageList.value = []
  analysisImageList.value = []
}

const handleAdd = () => {
  isEdit.value = false
  resetQuestionForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(questionForm, row)
  
  if (row.options) {
    try {
      const parsedOptions = JSON.parse(row.options)
      options.value = parsedOptions.map(opt => ({
        ...opt,
        imageList: opt.image ? [{ name: opt.image, url: opt.image }] : [],
        image: opt.image || ''
      }))
    } catch {
      options.value = [
        { label: 'A', content: '', imageList: [], image: '' },
        { label: 'B', content: '', imageList: [], image: '' },
        { label: 'C', content: '', imageList: [], image: '' },
        { label: 'D', content: '', imageList: [], image: '' }
      ]
    }
  }
  
  titleImageList.value = row.titleImage ? [{ name: 'image', url: row.titleImage }] : []
  answerImageList.value = row.answerImage ? [{ name: 'image', url: row.answerImage }] : []
  analysisImageList.value = row.analysisImage ? [{ name: 'image', url: row.analysisImage }] : []
  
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

const handleTitleImageSuccess = (response) => {
  if (response.code === 200) {
    questionForm.titleImage = response.data
    titleImageList.value = [{ name: 'image', url: response.data }]
  }
}

const handleTitleImageRemove = (file, fileList) => {
  questionForm.titleImage = ''
  titleImageList.value = []
}

const handleAnswerImageSuccess = (response) => {
  if (response.code === 200) {
    questionForm.answerImage = response.data
    answerImageList.value = [{ name: 'image', url: response.data }]
  }
}

const handleAnswerImageRemove = (file, fileList) => {
  questionForm.answerImage = ''
  answerImageList.value = []
}

const handleAnalysisImageSuccess = (response) => {
  if (response.code === 200) {
    questionForm.analysisImage = response.data
    analysisImageList.value = [{ name: 'image', url: response.data }]
  }
}

const handleAnalysisImageRemove = (file, fileList) => {
  questionForm.analysisImage = ''
  analysisImageList.value = []
}

const handleOptionImageSuccess = (index, response) => {
  if (response.code === 200) {
    options.value[index].image = response.data
    options.value[index].imageList = [{ name: 'image', url: response.data }]
  }
}

const handleOptionImageRemove = (index) => {
  options.value[index].image = ''
  options.value[index].imageList = []
}

const handleImageSelect = (file, type, optionIndex = null) => {
  if (!file.raw) return
  
  const reader = new FileReader()
  reader.onload = (e) => {
    cropperImageSrc.value = e.target.result
    currentCropContext.value = { type, optionIndex }
    cropperVisible.value = true
  }
  reader.readAsDataURL(file.raw)
}

const handleImageAction = (file, type, optionIndex = null) => {
  const url = file.response?.data || file.url
  if (!url) return
  
  previewImageUrl.value = url
  currentPreviewContext.value = { type, optionIndex }
  previewVisible.value = true
}

const handleStartCropFromPreview = () => {
  previewVisible.value = false
  cropperImageSrc.value = previewImageUrl.value
  currentCropContext.value = { ...currentPreviewContext.value }
  cropperVisible.value = true
}

const handleCropSuccess = async (cropData) => {
  const { blob, name } = cropData
  const { type, optionIndex } = currentCropContext.value
  
  const file = new File([blob], name, { type: blob.type })
  
  try {
    const res = await uploadImage(file)
    if (res.code === 200) {
      const imageUrl = res.data
      
      switch (type) {
        case 'title':
          questionForm.titleImage = imageUrl
          titleImageList.value = [{ name: name, url: imageUrl, response: { data: imageUrl } }]
          break
        case 'answer':
          questionForm.answerImage = imageUrl
          answerImageList.value = [{ name: name, url: imageUrl, response: { data: imageUrl } }]
          break
        case 'analysis':
          questionForm.analysisImage = imageUrl
          analysisImageList.value = [{ name: name, url: imageUrl, response: { data: imageUrl } }]
          break
        case 'option':
          if (optionIndex !== null && options.value[optionIndex]) {
            options.value[optionIndex].image = imageUrl
            options.value[optionIndex].imageList = [{ name: name, url: imageUrl, response: { data: imageUrl } }]
          }
          break
      }
      
      ElMessage.success('图片上传成功')
    }
  } catch (error) {
    ElMessage.error('图片上传失败')
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  if (questionForm.type === 1 || questionForm.type === 2) {
    const optionsToSave = options.value
      .filter(opt => opt.content.trim() || opt.image)
      .map(opt => ({
        label: opt.label,
        content: opt.content,
        image: opt.image
      }))
    
    questionForm.options = JSON.stringify(optionsToSave)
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

const handleImportCommand = (command) => {
  if (command === 'template') {
    handleDownloadTemplate()
  } else {
    importType.value = command
    currentFile.value = null
    if (excelUploadRef.value) excelUploadRef.value.clearFiles()
    if (wordUploadRef.value) wordUploadRef.value.clearFiles()
    importDialogVisible.value = true
  }
}

const handleExcelFileChange = (file) => {
  currentFile.value = file.raw
}

const handleWordFileChange = (file) => {
  currentFile.value = file.raw
}

const handleDownloadTemplate = async () => {
  try {
    const res = await exportTemplate()
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '题目导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    ElMessage.success('模板下载成功')
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

const handleImport = async () => {
  if (!currentFile.value) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  importLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', currentFile.value)
    
    const res = importType.value === 'excel' 
      ? await importFromExcel(formData)
      : await importFromWord(formData)
    
    if (res.code === 200) {
      importResult.value = res.data
      importDialogVisible.value = false
      importResultVisible.value = true
      fetchData()
    }
  } catch (error) {
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

const handleImportResultClose = () => {
  importResultVisible.value = false
  importResult.value = {
    successCount: 0,
    failCount: 0,
    totalCount: 0,
    errors: []
  }
}

const handleExportAll = async () => {
  try {
    const res = await exportToExcel(null)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `题目列表_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleExportSelected = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要导出的题目')
    return
  }
  
  try {
    const res = await exportToExcel(selectedIds.value)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `选中题目_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的题目')
    return
  }
  
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 道题目吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await batchDeleteQuestion(selectedIds.value)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      selectedIds.value = []
      fetchData()
    }
  })
}

const handleBatchUpdateCategory = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要修改的题目')
    return
  }
  batchCategoryId.value = null
  batchCategoryVisible.value = true
}

const handleBatchCategorySubmit = async () => {
  if (!batchCategoryId.value) {
    ElMessage.warning('请选择分类')
    return
  }
  
  batchLoading.value = true
  try {
    const res = await batchUpdateCategory({
      ids: selectedIds.value,
      categoryId: batchCategoryId.value
    })
    if (res.code === 200) {
      ElMessage.success('修改成功')
      batchCategoryVisible.value = false
      selectedIds.value = []
      fetchData()
    }
  } finally {
    batchLoading.value = false
  }
}

const handleToggleFavorite = async (row) => {
  const res = await toggleFavorite(row.id)
  if (res.code === 200) {
    const currentState = favoriteMap.get(row.id)
    favoriteMap.set(row.id, !currentState)
    ElMessage.success(currentState ? '取消收藏成功' : '收藏成功')
  }
}

onMounted(() => {
  fetchCategoryList()
  fetchData()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.import-info {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.import-info p {
  margin: 5px 0;
  color: #606266;
}

.import-info ul {
  margin: 10px 0 0 20px;
  padding: 0;
}

.import-info li {
  margin: 5px 0;
  color: #606266;
  font-size: 13px;
}

.import-result {
  text-align: center;
}

.result-summary {
  display: flex;
  justify-content: center;
  gap: 40px;
}

.success-stat {
  color: #67c23a;
}

.fail-stat {
  color: #f56c6c;
}

.error-list {
  max-height: 200px;
  overflow-y: auto;
  text-align: left;
  background: #fff0f0;
  border-radius: 4px;
  padding: 10px;
}

.error-item {
  color: #f56c6c;
  font-size: 13px;
  padding: 5px 0;
  border-bottom: 1px solid #ffd0d0;
}

.error-item:last-child {
  border-bottom: none;
}
</style>
