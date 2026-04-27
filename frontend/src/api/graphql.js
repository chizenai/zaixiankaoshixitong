import request from '@/utils/request'

export function graphqlQuery(queryDTO) {
  return request({
    url: '/graphql/query',
    method: 'post',
    data: queryDTO
  })
}

export function getSupportedEntities() {
  return request({
    url: '/graphql/entities',
    method: 'get'
  })
}

export function getEntitySchema(entity) {
  return request({
    url: `/graphql/schema/${entity}`,
    method: 'get'
  })
}

export function queryQuestions(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'question',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}

export function queryExams(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'exam',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}

export function queryUsers(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'user',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}

export function queryExamRecords(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'examRecord',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}

export function queryOperationLogs(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'operationLog',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}

export function queryRequestLogs(fields, where, orderBy, pageNum = 1, pageSize = 10) {
  return graphqlQuery({
    entity: 'requestLog',
    fields,
    where,
    orderBy,
    pageNum,
    pageSize
  })
}
