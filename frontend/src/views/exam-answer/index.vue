<template>
  <div style="height: 100vh; background: #f0f2f5;">
    <el-container style="height: 100%;">
      <el-header style="background: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 24px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
        <div style="display: flex; align-items: center;">
          <el-icon :size="28" style="color: #409eff; margin-right: 12px;"><Reading /></el-icon>
          <span style="font-size: 18px; font-weight: 600;">{{ exam?.name || '在线答题' }}</span>
        </div>
        
        <div style="display: flex; align-items: center;">
          <div style="margin-right: 24px;">
            <el-tag type="primary" size="large">
              剩余时间: {{ formatTime(remainingTime) }}
            </el-tag>
          </div>
          <div style="margin-right: 24px;">
            答题进度: {{ progress.answered }} / {{ progress.total }}
          </div>
          <el-button type="danger" @click="handleSubmit">提交试卷</el-button>
        </div>
      </el-header>
      
      <el-container>
        <el-aside width="220px" style="background: #fff; padding: 16px; overflow-y: auto;">
          <div style="font-weight: 600; margin-bottom: 12px; color: #303133;">题目导航</div>
          <div style="display: flex; flex-wrap: wrap;">
            <div
              v-for="(q, index) in questions"
              :key="q.id"
              class="nav-dot"
              :class="{
                current: currentIndex === index,
                answered: isAnswered(q.id)
              }"
              @click="goToQuestion(index)"
            >
              {{ index + 1 }}
            </div>
          </div>
          
          <div style="margin-top: 20px; padding-top: 16px; border-top: 1px solid #eee;">
            <div style="margin-bottom: 8px; color: #909399; font-size: 12px;">图例</div>
            <div style="display: flex; align-items: center; margin-bottom: 8px;">
              <div class="nav-dot answered" style="width: 20px; height: 20px; line-height: 20px; font-size: 12px; margin: 0;"></div>
              <span style="margin-left: 8px; font-size: 12px;">已作答</span>
            </div>
            <div style="display: flex; align-items: center; margin-bottom: 8px;">
              <div class="nav-dot current" style="width: 20px; height: 20px; line-height: 20px; font-size: 12px; margin: 0;"></div>
              <span style="margin-left: 8px; font-size: 12px;">当前题</span>
            </div>
            <div style="display: flex; align-items: center;">
              <div class="nav-dot" style="width: 20px; height: 20px; line-height: 20px; font-size: 12px; margin: 0;"></div>
              <span style="margin-left: 8px; font-size: 12px;">未作答</span>
            </div>
          </div>
        </el-aside>
        
        <el-main style="overflow-y: auto; padding: 24px;">
          <div v-if="questions.length > 0 && currentQuestion" class="question-card">
            <div style="display: flex; align-items: center; margin-bottom: 16px;">
              <span class="question-number">{{ currentIndex + 1 }}</span>
              <span class="question-type-tag">{{ getQuestionTypeName(currentQuestion.type) }}</span>
              <span style="color: #909399; font-size: 14px;">
                ({{ currentQuestion.score }}分)
              </span>
            </div>
            
            <div class="exam-question-title" v-html="currentQuestion.title"></div>
            
            <div v-if="currentQuestion.type === 1 || currentQuestion.type === 2">
              <div
                v-for="opt in questionOptions"
                :key="opt.label"
                class="exam-option"
                :class="{ selected: isOptionSelected(opt.label) }"
                @click="toggleOption(opt.label)"
              >
                <span style="font-weight: 600; margin-right: 8px;">{{ opt.label }}.</span>
                <span>{{ opt.content }}</span>
              </div>
            </div>
            
            <div v-else-if="currentQuestion.type === 3">
              <el-radio-group v-model="currentAnswer" @change="autoSaveAnswer">
                <el-radio value="正确">正确</el-radio>
                <el-radio value="错误">错误</el-radio>
              </el-radio-group>
            </div>
            
            <div v-else>
              <el-input
                v-model="currentAnswer"
                type="textarea"
                :rows="6"
                placeholder="请输入您的答案"
                @input="autoSaveAnswer"
              />
            </div>
            
            <el-divider />
            
            <div style="margin-bottom: 12px; font-weight: 600; color: #606266;">
              <el-icon style="margin-right: 4px;"><Edit /></el-icon>
              草稿区
            </div>
            <el-input
              v-model="currentDraft"
              type="textarea"
              :rows="3"
              placeholder="在此记录您的草稿，不会作为答案提交"
              @input="autoSaveDraft"
              style="margin-bottom: 20px;"
            />
            
            <div style="display: flex; justify-content: space-between;">
              <el-button :disabled="currentIndex === 0" @click="prevQuestion">
                <el-icon><ArrowLeft /></el-icon>
                上一题
              </el-button>
              <el-button :disabled="currentIndex === questions.length - 1" @click="nextQuestion">
                下一题
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
          
          <el-empty v-else description="暂无题目" />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getExamById, getExamQuestions, saveAnswer, saveDraft, getProgress, submitExam } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const examId = computed(() => route.params.examId)

const exam = ref(null)
const questions = ref([])
const currentIndex = ref(0)
const currentAnswer = ref('')
const currentDraft = ref('')
const remainingTime = ref(0)
const timer = ref(null)
const answers = ref({})
const drafts = ref({})
const progress = ref({
  total: 0,
  answered: 0
})

const currentQuestion = computed(() => questions.value[currentIndex.value])

const questionOptions = computed(() => {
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

const formatTime = (seconds) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const isAnswered = (questionId) => {
  return !!answers.value[questionId]
}

const isOptionSelected = (label) => {
  if (currentQuestion.value?.type === 1) {
    return currentAnswer.value === label
  } else if (currentQuestion.value?.type === 2) {
    const selected = currentAnswer.value?.split(',') || []
    return selected.includes(label)
  }
  return false
}

const toggleOption = (label) => {
  if (currentQuestion.value?.type === 1) {
    currentAnswer.value = label
  } else if (currentQuestion.value?.type === 2) {
    const selected = currentAnswer.value?.split(',') || []
    const index = selected.indexOf(label)
    if (index > -1) {
      selected.splice(index, 1)
    } else {
      selected.push(label)
    }
    currentAnswer.value = selected.sort().join(',')
  }
  autoSaveAnswer()
}

const autoSaveAnswer = () => {
  if (!currentQuestion.value) return
  answers.value[currentQuestion.value.id] = currentAnswer.value
  updateProgress()
  
  saveAnswer({
    examId: examId.value,
    questionId: currentQuestion.value.id,
    userAnswer: currentAnswer.value
  }).catch(() => {})
}

const autoSaveDraft = () => {
  if (!currentQuestion.value) return
  drafts.value[currentQuestion.value.id] = currentDraft.value
  
  saveDraft({
    examId: examId.value,
    questionId: currentQuestion.value.id,
    draft: currentDraft.value
  }).catch(() => {})
}

const updateProgress = () => {
  const answered = Object.keys(answers.value).filter(id => answers.value[id]).length
  progress.value.answered = answered
}

const goToQuestion = (index) => {
  currentIndex.value = index
  currentAnswer.value = answers.value[questions.value[index].id] || ''
  currentDraft.value = drafts.value[questions.value[index].id] || ''
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    goToQuestion(currentIndex.value - 1)
  }
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    goToQuestion(currentIndex.value + 1)
  }
}

const handleSubmit = () => {
  const unanswered = progress.value.total - progress.value.answered
  const message = unanswered > 0 
    ? `您还有 ${unanswered} 道题目未作答，确定要提交吗？`
    : '确定要提交试卷吗？提交后不可修改。'
  
  ElMessageBox.confirm(message, '提示', {
    type: 'warning',
    confirmButtonText: '确定提交',
    cancelButtonText: '继续答题'
  }).then(async () => {
    const res = await submitExam(examId.value)
    if (res.code === 200) {
      router.push(`/exam-result/${res.data.id}`)
    }
  })
}

const fetchData = async () => {
  const [examRes, questionsRes] = await Promise.all([
    getExamById(examId.value),
    getExamQuestions(examId.value)
  ])
  
  if (examRes.code === 200) {
    exam.value = examRes.data
    remainingTime.value = examRes.data.duration * 60
  }
  
  if (questionsRes.code === 200) {
    questions.value = questionsRes.data || []
    progress.value.total = questions.value.length
    
    if (questions.value.length > 0) {
      currentAnswer.value = answers.value[questions.value[0].id] || ''
      currentDraft.value = drafts.value[questions.value[0].id] || ''
    }
  }
  
  try {
    const progressRes = await getProgress(examId.value)
    if (progressRes.code === 200) {
      progress.value.answered = progressRes.data?.answered || 0
    }
  } catch (e) {
    console.error(e)
  }
}

const startTimer = () => {
  timer.value = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
      if (remainingTime.value === 0) {
        ElMessageBox.alert('考试时间已到，将自动提交试卷', '提示', {
          type: 'warning',
          callback: () => {
            submitExam(examId.value).then(res => {
              if (res.code === 200) {
                router.push(`/exam-result/${res.data.id}`)
              }
            })
          }
        })
      }
    }
  }, 1000)
}

watch(currentIndex, (newIndex) => {
  if (questions.value[newIndex]) {
    currentAnswer.value = answers.value[questions.value[newIndex].id] || ''
    currentDraft.value = drafts.value[questions.value[newIndex].id] || ''
  }
})

onMounted(() => {
  fetchData()
  startTimer()
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>
