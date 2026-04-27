<template>
  <div>
    <h2 style="margin-bottom: 20px; color: var(--text-color);">日志管理</h2>
    
    <div class="card-container mb-20">
      <h3 style="margin-bottom: 16px;">日志统计（近7天）</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="text-center">
              <div style="font-size: 24px; font-weight: bold; color: #409eff;">
                {{ statistics.weekOperationCount || 0 }}
              </div>
              <div style="margin-top: 8px; color: #909399;">
                操作日志总数
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="text-center">
              <div style="font-size: 24px; font-weight: bold; color: #67c23a;">
                {{ statistics.successOperationCount || 0 }}
              </div>
              <div style="margin-top: 8px; color: #909399;">
                成功操作数
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="text-center">
              <div style="font-size: 24px; font-weight: bold; color: #e6a23c;">
                {{ statistics.weekRequestCount || 0 }}
              </div>
              <div style="margin-top: 8px; color: #909399;">
                请求日志总数
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="text-center">
              <div style="font-size: 24px; font-weight: bold; color: #f56c6c;">
                {{ statistics.errorRequestCount || 0 }}
              </div>
              <div style="margin-top: 8px; color: #909399;">
                错误请求数
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="card-container">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="操作日志" name="operation">
          <el-form :inline="true" :model="operationQuery" class="mb-20">
            <el-form-item label="用户名">
              <el-input v-model="operationQuery.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="模块">
              <el-select v-model="operationQuery.module" placeholder="请选择模块" clearable>
                <el-option label="题库管理" value="题库管理" />
                <el-option label="用户管理" value="用户管理" />
                <el-option label="考试管理" value="考试管理" />
                <el-option label="系统管理" value="系统管理" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作">
              <el-input v-model="operationQuery.operation" placeholder="请输入操作描述" clearable />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="operationQuery.status" placeholder="请选择状态" clearable>
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间">
              <el-date-picker
                v-model="operationQuery.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD HH:mm:ss"
                :default-time="['00:00:00', '23:59:59']"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchOperationLogs">搜索</el-button>
              <el-button @click="resetOperationQuery">重置</el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="operationList" v-loading="operationLoading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="操作用户" width="120" />
            <el-table-column prop="module" label="模块" width="100" />
            <el-table-column prop="operation" label="操作" min-width="150" />
            <el-table-column prop="method" label="方法" min-width="200" show-overflow-tooltip />
            <el-table-column prop="ip" label="IP地址" width="140" />
            <el-table-column prop="time" label="耗时(ms)" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.time > 1000 ? '#f56c6c' : '#909399' }">
                  {{ row.time }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="操作时间" width="180" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewOperationDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="operationPage.pageNum"
            v-model:page-size="operationPage.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="operationPage.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="searchOperationLogs"
            @current-change="searchOperationLogs"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-tab-pane>
        
        <el-tab-pane label="请求日志" name="request">
          <el-form :inline="true" :model="requestQuery" class="mb-20">
            <el-form-item label="请求路径">
              <el-input v-model="requestQuery.requestUri" placeholder="请输入请求路径" clearable />
            </el-form-item>
            <el-form-item label="请求方法">
              <el-select v-model="requestQuery.requestMethod" placeholder="请选择方法" clearable>
                <el-option label="GET" value="GET" />
                <el-option label="POST" value="POST" />
                <el-option label="PUT" value="PUT" />
                <el-option label="DELETE" value="DELETE" />
              </el-select>
            </el-form-item>
            <el-form-item label="响应状态">
              <el-select v-model="requestQuery.responseStatus" placeholder="请选择状态码" clearable>
                <el-option label="200" :value="200" />
                <el-option label="400" :value="400" />
                <el-option label="401" :value="401" />
                <el-option label="403" :value="403" />
                <el-option label="404" :value="404" />
                <el-option label="500" :value="500" />
              </el-select>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="requestQuery.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="时间">
              <el-date-picker
                v-model="requestQuery.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD HH:mm:ss"
                :default-time="['00:00:00', '23:59:59']"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchRequestLogs">搜索</el-button>
              <el-button @click="resetRequestQuery">重置</el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="requestList" v-loading="requestLoading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="traceId" label="TraceId" width="180" />
            <el-table-column prop="requestUri" label="请求路径" min-width="200" show-overflow-tooltip />
            <el-table-column prop="requestMethod" label="方法" width="100">
              <template #default="{ row }">
                <el-tag :type="getRequestMethodTagType(row.requestMethod)" size="small">
                  {{ row.requestMethod }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="responseStatus" label="状态码" width="100">
              <template #default="{ row }">
                <el-tag :type="getResponseStatusTagType(row.responseStatus)" size="small">
                  {{ row.responseStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="executionTime" label="耗时(ms)" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.executionTime > 3000 ? '#f56c6c' : row.executionTime > 1000 ? '#e6a23c' : '#909399' }">
                  {{ row.executionTime }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="ip" label="IP地址" width="140" />
            <el-table-column prop="username" label="用户" width="120" />
            <el-table-column prop="createTime" label="请求时间" width="180" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewRequestDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="requestPage.pageNum"
            v-model:page-size="requestPage.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="requestPage.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="searchRequestLogs"
            @current-change="searchRequestLogs"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <el-dialog v-model="operationDetailVisible" title="操作日志详情" width="70%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ operationDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="操作用户">{{ operationDetail.username }}</el-descriptions-item>
        <el-descriptions-item label="模块">{{ operationDetail.module }}</el-descriptions-item>
        <el-descriptions-item label="操作">{{ operationDetail.operation }}</el-descriptions-item>
        <el-descriptions-item label="方法" :span="2">{{ operationDetail.method }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ operationDetail.ip }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ operationDetail.time }} ms</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="operationDetail.status === 1 ? 'success' : 'danger'" size="small">
            {{ operationDetail.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ operationDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="User-Agent" :span="2">{{ operationDetail.userAgent }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input
            v-model="operationDetail.params"
            type="textarea"
            :rows="4"
            readonly
          />
        </el-descriptions-item>
        <el-descriptions-item v-if="operationDetail.errorMsg" label="错误信息" :span="2">
          <el-input
            v-model="operationDetail.errorMsg"
            type="textarea"
            :rows="3"
            readonly
            style="color: #f56c6c;"
          />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
    
    <el-dialog v-model="requestDetailVisible" title="请求日志详情" width="70%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ requestDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="TraceId">{{ requestDetail.traceId }}</el-descriptions-item>
        <el-descriptions-item label="请求路径" :span="2">{{ requestDetail.requestUri }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">
          <el-tag :type="getRequestMethodTagType(requestDetail.requestMethod)" size="small">
            {{ requestDetail.requestMethod }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="响应状态">
          <el-tag :type="getResponseStatusTagType(requestDetail.responseStatus)" size="small">
            {{ requestDetail.responseStatus }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ requestDetail.ip }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ requestDetail.executionTime }} ms</el-descriptions-item>
        <el-descriptions-item label="用户">{{ requestDetail.username || '未登录' }}</el-descriptions-item>
        <el-descriptions-item label="请求时间">{{ requestDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="User-Agent" :span="2">{{ requestDetail.userAgent }}</el-descriptions-item>
        <el-descriptions-item v-if="requestDetail.requestParams" label="请求参数" :span="2">
          <el-input
            v-model="requestDetail.requestParams"
            type="textarea"
            :rows="3"
            readonly
          />
        </el-descriptions-item>
        <el-descriptions-item v-if="requestDetail.requestBody" label="请求体" :span="2">
          <el-input
            v-model="requestDetail.requestBody"
            type="textarea"
            :rows="4"
            readonly
          />
        </el-descriptions-item>
        <el-descriptions-item v-if="requestDetail.responseBody" label="响应体" :span="2">
          <el-input
            v-model="requestDetail.responseBody"
            type="textarea"
            :rows="6"
            readonly
          />
        </el-descriptions-item>
        <el-descriptions-item v-if="requestDetail.errorMsg" label="错误信息" :span="2">
          <el-input
            v-model="requestDetail.errorMsg"
            type="textarea"
            :rows="3"
            readonly
            style="color: #f56c6c;"
          />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  getOperationLogList,
  getOperationLogDetail,
  getRequestLogList,
  getRequestLogDetail,
  getLogStatistics
} from '@/api/log'

const activeTab = ref('operation')
const loading = ref(false)
const operationLoading = ref(false)
const requestLoading = ref(false)

const statistics = ref({})

const operationList = ref([])
const operationQuery = reactive({
  username: '',
  module: '',
  operation: '',
  status: null,
  dateRange: null
})
const operationPage = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const requestList = ref([])
const requestQuery = reactive({
  requestUri: '',
  requestMethod: '',
  responseStatus: null,
  username: '',
  dateRange: null
})
const requestPage = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const operationDetailVisible = ref(false)
const operationDetail = ref({})

const requestDetailVisible = ref(false)
const requestDetail = ref({})

const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await getLogStatistics()
    if (res.code === 200) {
      statistics.value = res.data || {}
    }
  } finally {
    loading.value = false
  }
}

const searchOperationLogs = async () => {
  operationLoading.value = true
  try {
    const params = {
      pageNum: operationPage.pageNum,
      pageSize: operationPage.pageSize,
      username: operationQuery.username || undefined,
      module: operationQuery.module || undefined,
      operation: operationQuery.operation || undefined,
      status: operationQuery.status
    }
    
    if (operationQuery.dateRange && operationQuery.dateRange.length === 2) {
      params.startTime = operationQuery.dateRange[0]
      params.endTime = operationQuery.dateRange[1]
    }
    
    const res = await getOperationLogList(params)
    if (res.code === 200) {
      operationList.value = res.data?.records || []
      operationPage.total = res.data?.total || 0
    }
  } finally {
    operationLoading.value = false
  }
}

const resetOperationQuery = () => {
  operationQuery.username = ''
  operationQuery.module = ''
  operationQuery.operation = ''
  operationQuery.status = null
  operationQuery.dateRange = null
  operationPage.pageNum = 1
  searchOperationLogs()
}

const searchRequestLogs = async () => {
  requestLoading.value = true
  try {
    const params = {
      pageNum: requestPage.pageNum,
      pageSize: requestPage.pageSize,
      requestUri: requestQuery.requestUri || undefined,
      requestMethod: requestQuery.requestMethod || undefined,
      responseStatus: requestQuery.responseStatus,
      username: requestQuery.username || undefined
    }
    
    if (requestQuery.dateRange && requestQuery.dateRange.length === 2) {
      params.startTime = requestQuery.dateRange[0]
      params.endTime = requestQuery.dateRange[1]
    }
    
    const res = await getRequestLogList(params)
    if (res.code === 200) {
      requestList.value = res.data?.records || []
      requestPage.total = res.data?.total || 0
    }
  } finally {
    requestLoading.value = false
  }
}

const resetRequestQuery = () => {
  requestQuery.requestUri = ''
  requestQuery.requestMethod = ''
  requestQuery.responseStatus = null
  requestQuery.username = ''
  requestQuery.dateRange = null
  requestPage.pageNum = 1
  searchRequestLogs()
}

const viewOperationDetail = async (row) => {
  try {
    const res = await getOperationLogDetail(row.id)
    if (res.code === 200) {
      operationDetail.value = res.data || {}
      operationDetailVisible.value = true
    }
  } catch (error) {
    operationDetail.value = row
    operationDetailVisible.value = true
  }
}

const viewRequestDetail = async (row) => {
  try {
    const res = await getRequestLogDetail(row.id)
    if (res.code === 200) {
      requestDetail.value = res.data || {}
      requestDetailVisible.value = true
    }
  } catch (error) {
    requestDetail.value = row
    requestDetailVisible.value = true
  }
}

const getRequestMethodTagType = (method) => {
  const types = {
    'GET': 'success',
    'POST': 'primary',
    'PUT': 'warning',
    'DELETE': 'danger'
  }
  return types[method] || 'info'
}

const getResponseStatusTagType = (status) => {
  if (!status) return 'info'
  if (status >= 200 && status < 300) return 'success'
  if (status >= 300 && status < 400) return 'warning'
  if (status >= 400 && status < 500) return 'warning'
  if (status >= 500) return 'danger'
  return 'info'
}

onMounted(() => {
  loadStatistics()
  searchOperationLogs()
  searchRequestLogs()
})
</script>
