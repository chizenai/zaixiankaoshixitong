import request from '@/utils/request'

export function toggleFavorite(questionId) {
  return request({
    url: `/favorite/toggle/${questionId}`,
    method: 'post'
  })
}

export function checkFavorite(questionId) {
  return request({
    url: `/favorite/check/${questionId}`,
    method: 'get'
  })
}

export function getFavoriteList(params) {
  return request({
    url: '/favorite/list',
    method: 'get',
    params
  })
}

export function removeFavorite(id) {
  return request({
    url: `/favorite/${id}`,
    method: 'delete'
  })
}

export function batchRemoveFavorite(ids) {
  return request({
    url: '/favorite/batch',
    method: 'delete',
    data: ids
  })
}
