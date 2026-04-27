import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useQuestionStore = defineStore('question', () => {
  const questionList = ref([])
  const currentQuestion = ref(null)
  const questionCategories = ref([])
  const selectedCategory = ref(null)
  const searchKeyword = ref('')
  const questionType = ref(null)
  const difficulty = ref(null)

  const totalCount = computed(() => questionList.value.length)

  const setQuestionList = (list) => {
    questionList.value = list
  }

  const setCurrentQuestion = (question) => {
    currentQuestion.value = question
  }

  const setQuestionCategories = (categories) => {
    questionCategories.value = categories
  }

  const setSelectedCategory = (category) => {
    selectedCategory.value = category
  }

  const setSearchKeyword = (keyword) => {
    searchKeyword.value = keyword
  }

  const setQuestionType = (type) => {
    questionType.value = type
  }

  const setDifficulty = (difficultyLevel) => {
    difficulty.value = difficultyLevel
  }

  const clearFilters = () => {
    selectedCategory.value = null
    searchKeyword.value = ''
    questionType.value = null
    difficulty.value = null
  }

  const addQuestion = (question) => {
    questionList.value.unshift(question)
  }

  const updateQuestion = (question) => {
    const index = questionList.value.findIndex(q => q.id === question.id)
    if (index !== -1) {
      questionList.value[index] = question
    }
  }

  const removeQuestion = (id) => {
    const index = questionList.value.findIndex(q => q.id === id)
    if (index !== -1) {
      questionList.value.splice(index, 1)
    }
  }

  const getQuestionById = (id) => {
    return questionList.value.find(q => q.id === id) || null
  }

  const filterQuestions = () => {
    let filtered = [...questionList.value]

    if (selectedCategory.value) {
      filtered = filtered.filter(q => q.categoryId === selectedCategory.value)
    }

    if (searchKeyword.value) {
      const keyword = searchKeyword.value.toLowerCase()
      filtered = filtered.filter(q => 
        q.title?.toLowerCase().includes(keyword) ||
        q.answer?.toLowerCase().includes(keyword) ||
        q.analysis?.toLowerCase().includes(keyword)
      )
    }

    if (questionType.value !== null && questionType.value !== undefined) {
      filtered = filtered.filter(q => q.type === questionType.value)
    }

    if (difficulty.value !== null && difficulty.value !== undefined) {
      filtered = filtered.filter(q => q.difficulty === difficulty.value)
    }

    return filtered
  }

  return {
    questionList,
    currentQuestion,
    questionCategories,
    selectedCategory,
    searchKeyword,
    questionType,
    difficulty,
    totalCount,
    setQuestionList,
    setCurrentQuestion,
    setQuestionCategories,
    setSelectedCategory,
    setSearchKeyword,
    setQuestionType,
    setDifficulty,
    clearFilters,
    addQuestion,
    updateQuestion,
    removeQuestion,
    getQuestionById,
    filterQuestions
  }
}, {
  persist: {
    key: 'question',
    storage: sessionStorage,
    paths: ['questionCategories']
  }
})
