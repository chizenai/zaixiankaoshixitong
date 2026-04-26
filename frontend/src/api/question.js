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
