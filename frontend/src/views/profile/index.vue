<template>
  <div>
    <h2 style="margin-bottom: 20px; color: #303133;">个人中心</h2>
    
    <el-row :gutter="20" class="profile-row">
      <el-col :span="8">
        <el-tabs v-model="leftTab" class="left-tabs">
          <el-tab-pane label="个人信息" name="info">
            <div class="card-container profile-card" style="min-height: 400px;">
              <div style="text-align: center; padding: 20px;">
                <el-avatar :size="80" style="background: #409eff; margin-bottom: 16px;">
                  {{ userInfo?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <h3 style="margin-bottom: 8px;">{{ userInfo?.nickname || '-' }}</h3>
                <p style="color: #909399; margin-bottom: 16px;">{{ userInfo?.username }}</p>
                <el-tag :type="roleTag.type" size="large">
                  {{ roleTag.label }}
                </el-tag>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-col>
      
      <el-col :span="16">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="info">
            <div class="card-container profile-card" style="min-height: 400px;">
              <el-form :model="infoForm" :rules="infoRules" ref="infoFormRef" label-width="100px">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                    <el-radio :value="0">保密</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="handleUpdateInfo">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <div class="card-container profile-card" style="min-height: 400px;">
              <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" style="max-width: 400px;">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { updateProfile, changePassword } from '@/api/user'

const userStore = useUserStore()
const activeTab = ref('info')
const leftTab = ref('info')
const infoFormRef = ref(null)
const passwordFormRef = ref(null)
const infoLoading = ref(false)
const passwordLoading = ref(false)

const userInfo = computed(() => userStore.userInfo)

const roleTag = computed(() => {
  const role = userStore.userInfo?.role
  if (role === 1) {
    return { type: 'danger', label: '管理员' }
  } else if (role === 2) {
    return { type: 'warning', label: '教师' }
  } else {
    return { type: 'success', label: '学生' }
  }
})

const infoForm = reactive({
  nickname: '',
  email: '',
  phone: '',
  gender: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleUpdateInfo = async () => {
  await infoFormRef.value?.validate()
  
  infoLoading.value = true
  try {
    const res = await updateProfile(infoForm)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      userStore.getUserInfoAction()
    }
  } finally {
    infoLoading.value = false
  }
}

const handleChangePassword = async () => {
  await passwordFormRef.value?.validate()
  
  passwordLoading.value = true
  try {
    const res = await changePassword(passwordForm)
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      passwordFormRef.value?.resetFields()
    }
  } finally {
    passwordLoading.value = false
  }
}

onMounted(() => {
  if (userStore.userInfo) {
    infoForm.nickname = userStore.userInfo.nickname || ''
    infoForm.email = userStore.userInfo.email || ''
    infoForm.phone = userStore.userInfo.phone || ''
    infoForm.gender = userStore.userInfo.gender || 0
  }
})
</script>
