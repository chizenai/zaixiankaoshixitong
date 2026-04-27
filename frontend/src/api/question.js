import request from '@/utils/request'

export function getQuestionList(params) {
  return request({
    url: '/question/list',
    method: 'get',
    params
  })
}

export function getQuestionById(id) {
  return request({
    url: `/question/${id}`,
    method: 'get'
  })
}

export function addQuestion(data) {
  return request({
    url: '/question',
    method: 'post',
    data
  })
}

export function updateQuestion(data) {
  return request({
    url: '/question',
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/question/${id}`,
    method: 'delete'
  })
}

export function batchDeleteQuestion(ids) {
  return request({
    url: '/question/batch',
    method: 'delete',
    data: ids
  })
}

export function batchUpdateCategory(data) {
  return request({
    url: '/question/batch/category',
    method: 'put',
    data
  })
}

export function getCategoryList() {
  return request({
    url: '/question-category/list',
    method: 'get'
  })
}

export function addCategory(data) {
  return request({
    url: '/question-category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/question-category',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: `/question-category/${id}`,
    method: 'delete'
  })
}

export function importFromExcel(formData) {
  return request({
    url: '/question/import/excel',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function importFromWord(formData) {
  return request({
    url: '/question/import/word',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function exportToExcel(ids) {
  return request({
    url: '/question/export/excel',
    method: 'get',
    params: { ids },
    responseType: 'blob'
  })
}

export function exportTemplate() {
  return request({
    url: '/question/export/template',
    method: 'get',
    responseType: 'blob'
  })
}
