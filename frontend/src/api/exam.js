import request from '@/utils/request'

export function getExamList(params) {
  return request({
    url: '/exam/list',
    method: 'get',
    params
  })
}

export function getExamById(id) {
  return request({
    url: `/exam/${id}`,
    method: 'get'
  })
}

export function createExam(data) {
  return request({
    url: '/exam',
    method: 'post',
    data
  })
}

export function createExamFromTemplate(templateId, data) {
  return request({
    url: `/exam/from-template/${templateId}`,
    method: 'post',
    data
  })
}

export function updateExam(data) {
  return request({
    url: '/exam',
    method: 'put',
    data
  })
}

export function publishExam(examId) {
  return request({
    url: `/exam/publish/${examId}`,
    method: 'post'
  })
}

export function deleteExam(id) {
  return request({
    url: `/exam/${id}`,
    method: 'delete'
  })
}

export function getExamQuestions(examId) {
  return request({
    url: `/exam/${examId}/questions/detail`,
    method: 'get'
  })
}

export function startExam(examId) {
  return request({
    url: `/exam-answer/start/${examId}`,
    method: 'post'
  })
}

export function saveAnswer(data) {
  return request({
    url: '/exam-answer/answer',
    method: 'post',
    data
  })
}

export function saveDraft(data) {
  return request({
    url: '/exam-answer/draft',
    method: 'post',
    data
  })
}

export function getProgress(examId) {
  return request({
    url: `/exam-answer/progress/${examId}`,
    method: 'get'
  })
}

export function submitExam(examId) {
  return request({
    url: `/exam-answer/submit/${examId}`,
    method: 'post'
  })
}

export function getExamTemplateList(params) {
  return request({
    url: '/exam-template/list',
    method: 'get',
    params
  })
}

export function getExamTemplateById(id) {
  return request({
    url: `/exam-template/${id}`,
    method: 'get'
  })
}

export function addExamTemplate(data) {
  return request({
    url: '/exam-template',
    method: 'post',
    data
  })
}

export function updateExamTemplate(data) {
  return request({
    url: '/exam-template',
    method: 'put',
    data
  })
}

export function deleteExamTemplate(id) {
  return request({
    url: `/exam-template/${id}`,
    method: 'delete'
  })
}
