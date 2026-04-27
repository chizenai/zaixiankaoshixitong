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

export function getPersonalScoreTrend(days) {
  return request({
    url: '/statistics/personal-trend',
    method: 'get',
    params: { days }
  })
}

export function getClassScoreTrend(params) {
  return request({
    url: '/statistics/class-trend',
    method: 'get',
    params
  })
}

export function getExamAnalysis(examId) {
  return request({
    url: `/statistics/exam-analysis/${examId}`,
    method: 'get'
  })
}
