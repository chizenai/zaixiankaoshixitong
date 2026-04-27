<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <el-icon :size="48" style="color: #409eff;">
          <Reading />
        </el-icon>
        <h2 style="margin-top: 16px; color: #303133;">在线考试系统</h2>
        <p style="color: #909399; margin-top: 8px;">请登录您的账号</p>
      </div>
      
      <el-form :model="loginForm" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            prefix-icon="User"
            @blur="handleUsernameBlur"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item v-if="showCaptcha" label="验证码" prop="captcha">
          <div class="captcha-row">
            <el-input 
              v-model="loginForm.captcha" 
              placeholder="请输入验证码" 
              prefix-icon="Key"
              maxlength="4"
              style="width: calc(100% - 130px);"
              @keyup.enter="handleLogin"
            />
            <div class="captcha-image" @click="refreshCaptcha">
              <img v-if="captchaImage" :src="captchaImage" alt="验证码" />
              <span v-else>点击刷新</span>
            </div>
          </div>
          <div class="captcha-tip">点击图片刷新验证码</div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%;" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-tips">
        <p style="color: #909399; font-size: 12px;">测试账号：</p>
        <p style="color: #606266; font-size: 12px;">管理员：admin / 123456</p>
        <p style="color: #606266; font-size: 12px;">教师：teacher / 123456</p>
        <p style="color: #606266; font-size: 12px;">学生：student / 123456</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import { getCaptcha } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const showCaptcha = ref(true)
const captchaImage = ref('')
const captchaUuid = ref('')

const loginForm = reactive({
  username: '',
  password: '',
  captcha: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const refreshCaptcha = async () => {
  try {
    const res = await getCaptcha()
    if (res.code === 200) {
      captchaImage.value = res.data.image
      captchaUuid.value = res.data.uuid
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

onMounted(() => {
  if (showCaptcha.value) {
    refreshCaptcha()
  }
})

const handleUsernameBlur = async () => {
  if (!loginForm.username || loginForm.username.trim() === '') {
    return
  }
}

const handleLogin = async () => {
  await formRef.value?.validate()
  
  const loginData = {
    username: loginForm.username,
    password: loginForm.password
  }
  
  if (showCaptcha.value) {
    if (!loginForm.captcha || loginForm.captcha.trim() === '') {
      ElMessage.warning('请输入验证码')
      return
    }
    loginData.captcha = loginForm.captcha
    loginData.captchaUuid = captchaUuid.value
  }
  
  loading.value = true
  try {
    const res = await userStore.loginAction(loginData)
    if (res.code === 200) {
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      if (res.code === 1001 || res.code === 1002 || res.code === 1003 || res.code === 1004 || res.code === 1005) {
        showCaptcha.value = true
        refreshCaptcha()
      }
    }
  } catch (error) {
    if (showCaptcha.value) {
      refreshCaptcha()
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-tips {
  margin-top: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.captcha-image {
  width: 120px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: #f5f7fa;
  overflow: hidden;
}

.captcha-image:hover {
  border-color: #409eff;
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: fill;
}

.captcha-image span {
  font-size: 12px;
  color: #909399;
}

.captcha-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
