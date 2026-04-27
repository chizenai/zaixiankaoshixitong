import request from '@/utils/request'

export function getOperationLogList(params) {
  return request({
    url: '/log/operation',
    method: 'get',
    params
  })
}

export function getOperationLogDetail(id) {
  return request({
    url: `/log/operation/${id}`,
    method: 'get'
  })
}

export function getRequestLogList(params) {
  return request({
    url: '/log/request',
    method: 'get',
    params
  })
}

export function getRequestLogDetail(id) {
  return request({
    url: `/log/request/${id}`,
    method: 'get'
  })
}

export function getLogStatistics() {
  return request({
    url: '/log/statistics',
    method: 'get'
  })
}
