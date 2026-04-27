import request from '@/utils/request'

export function createNotification(data) {
  return request({
    url: '/notification',
    method: 'post',
    data
  })
}

export function updateNotification(data) {
  return request({
    url: '/notification',
    method: 'put',
    data
  })
}

export function deleteNotification(id) {
  return request({
    url: `/notification/${id}`,
    method: 'delete'
  })
}

export function getNotificationList(params) {
  return request({
    url: '/notification/list',
    method: 'get',
    params
  })
}

export function getActiveNotifications() {
  return request({
    url: '/notification/active',
    method: 'get'
  })
}

export function getUnreadCount() {
  return request({
    url: '/notification/unread-count',
    method: 'get'
  })
}

export function getNotificationById(id) {
  return request({
    url: `/notification/${id}`,
    method: 'get'
  })
}
