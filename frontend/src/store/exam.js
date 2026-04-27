import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useExamStore = defineStore('exam', () => {
  const currentExam = ref(null)
  const examList = ref([])
  const currentExamRecord = ref(null)
  const answerCache = ref({})
  const draftCache = ref({})

  const setCurrentExam = (exam) => {
    currentExam.value = exam
  }

  const clearCurrentExam = () => {
    currentExam.value = null
    answerCache.value = {}
    draftCache.value = {}
  }

  const setExamList = (list) => {
    examList.value = list
  }

  const setCurrentExamRecord = (record) => {
    currentExamRecord.value = record
  }

  const setAnswer = (questionId, answer) => {
    answerCache.value[questionId] = answer
  }

  const getAnswer = (questionId) => {
    return answerCache.value[questionId] || null
  }

  const setDraft = (questionId, draft) => {
    draftCache.value[questionId] = draft
  }

  const getDraft = (questionId) => {
    return draftCache.value[questionId] || null
  }

  const clearAllAnswers = () => {
    answerCache.value = {}
    draftCache.value = {}
  }

  const getAnswerProgress = () => {
    const total = Object.keys(answerCache.value).filter(k => answerCache.value[k] !== null).length
    return {
      total,
      answered: total,
      unanswered: Object.keys(answerCache.value).length - total
    }
  }

  return {
    currentExam,
    examList,
    currentExamRecord,
    answerCache,
    draftCache,
    setCurrentExam,
    clearCurrentExam,
    setExamList,
    setCurrentExamRecord,
    setAnswer,
    getAnswer,
    setDraft,
    getDraft,
    clearAllAnswers,
    getAnswerProgress
  }
}, {
  persist: {
    key: 'exam',
    storage: localStorage,
    paths: ['answerCache', 'draftCache']
  }
})
