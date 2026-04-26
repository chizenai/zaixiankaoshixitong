import request from '@/utils/request'

export function getMyRecords() {
  return request({
    url: '/statistics/my-records',
    method: 'get'
  })
}

export function getExamDetail(examRecordId) {
  return request({
    url: `/statistics/exam-detail/${examRecordId}`,
    method: 'get'
  })
}

export function getRanking(examId) {
  return request({
    url: `/statistics/ranking/${examId}`,
    method: 'get'
  })
}

export function getClassStatistics(params) {
  return request({
    url: '/statistics/class',
    method: 'get',
    params
  })
}

export function getWrongAnalysis() {
  return request({
    url: '/statistics/wrong-analysis',
    method: 'get'
  })
}
