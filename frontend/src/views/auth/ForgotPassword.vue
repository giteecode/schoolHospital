<template>
  <div class="forgot-password-container">
    <!-- 左侧装饰区域 -->
    <div class="decoration">
      <div class="decoration-content">
        <div class="logo-section">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <h1 class="logo-title">校医院管理系统</h1>
          <p class="logo-subtitle">找回您的账号密码</p>
        </div>
      </div>
    </div>

    <!-- 右侧表单区域 -->
    <div class="form-section">
      <div class="form-box">
        <div class="form-header">
          <h2>忘记密码</h2>
          <p>请填写以下信息以重置您的密码</p>
        </div>

        <!-- 步骤指示器 -->
        <el-steps :active="currentStep" align-center class="steps">
          <el-step title="验证身份" />
          <el-step title="重置密码" />
          <el-step title="完成" />
        </el-steps>

        <!-- 步骤1: 验证身份 -->
        <el-form
          v-if="currentStep === 0"
          ref="verifyFormRef"
          :model="verifyForm"
          :rules="verifyRules"
          class="form"
        >
          <el-form-item prop="username">
            <div class="form-label">用户名</div>
            <el-input
              v-model="verifyForm.username"
              placeholder="请输入用户名"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="phone">
            <div class="form-label">邮箱</div>
            <el-input
              v-model="verifyForm.email"
              placeholder="请输入注册时的邮箱"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="verifyCode">
            <div class="form-label">验证码</div>
            <el-input
              v-model="verifyForm.verifyCode"
              placeholder="请输入验证码"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
              <template #append>
                <el-button
                  type="primary"
                  :disabled="countdown > 0"
                  :loading="sendingCode"
                  @click="sendVerifyCode"
                  style="width: 120px;"
                >
                  {{ countdown > 0 ? `${countdown}秒后重试` : '获取验证码' }}
                </el-button>
              </template>
            </el-input>
          </el-form-item>

          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="submit-button"
            @click="handleVerify"
          >
            下一步
          </el-button>
        </el-form>

        <!-- 步骤2: 重置密码 -->
        <el-form
          v-if="currentStep === 1"
          ref="resetFormRef"
          :model="resetForm"
          :rules="resetRules"
          class="form"
        >
          <el-form-item prop="newPassword">
            <div class="form-label">新密码</div>
            <el-input
              v-model="resetForm.newPassword"
              type="password"
              placeholder="请输入新密码（6-20位字符）"
              size="large"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <div class="form-label">确认密码</div>
            <el-input
              v-model="resetForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              size="large"
              show-password
              @keyup.enter="handleReset"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <div class="button-group">
            <el-button size="large" @click="currentStep = 0">
              上一步
            </el-button>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleReset"
            >
              重置密码
            </el-button>
          </div>
        </el-form>

        <!-- 步骤3: 完成 -->
        <div v-if="currentStep === 2" class="success-content">
          <el-result
            icon="success"
            title="密码重置成功"
            sub-title="您的密码已成功重置，请使用新密码登录"
          >
            <template #extra>
              <el-button type="primary" size="large" @click="goToLogin">
                返回登录
              </el-button>
            </template>
          </el-result>
        </div>

        <!-- 返回登录链接 -->
        <div v-if="currentStep < 2" class="footer">
          <span class="footer-text">想起密码了？</span>
          <el-link type="primary" :underline="false" @click="goToLogin">
            返回登录
          </el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()

const currentStep = ref(0)
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
const verifyFormRef = ref(null)
const resetFormRef = ref(null)

const verifyForm = reactive({
  username: '',
  email: '',
  verifyCode: ''
})

const resetForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const verifyRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度为4-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== resetForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 发送验证码
const sendVerifyCode = async () => {
  if (!verifyForm.username) {
    ElMessage.warning('请先输入用户名')
    return
  }
  if (!verifyForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  sendingCode.value = true
  try {
    await axios.post('/api/auth/send-verify-code', {
      username: verifyForm.username,
      email: verifyForm.email
    })
    ElMessage.success('验证码已发送到您的邮箱，请注意查收')

    // 开始倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '发送验证码失败')
  } finally {
    sendingCode.value = false
  }
}

// 验证身份
const handleVerify = async () => {
  if (!verifyFormRef.value) return

  await verifyFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      // 验证通过，进入下一步
      currentStep.value = 1
      ElMessage.success('验证成功，请设置新密码')
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '验证失败')
    } finally {
      loading.value = false
    }
  })
}

// 重置密码
const handleReset = async () => {
  if (!resetFormRef.value) return

  await resetFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await axios.post('/api/auth/forgot-password', {
        username: verifyForm.username,
        email: verifyForm.email,
        verifyCode: verifyForm.verifyCode,
        newPassword: resetForm.newPassword
      })

      currentStep.value = 2
      ElMessage.success('密码重置成功')
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '密码重置失败')
    } finally {
      loading.value = false
    }
  })
}

// 返回登录
const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.forgot-password-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-secondary);
}

/* 左侧装饰区域 */
.decoration {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-16);
  position: relative;
  overflow: hidden;
}

.decoration::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  animation: float 20s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  50% {
    transform: translate(-20px, 20px) rotate(5deg);
  }
}

.decoration-content {
  max-width: 500px;
  color: white;
  z-index: 1;
  text-align: center;
}

.logo-section {
  text-align: center;
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-6);
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-2xl);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.logo-icon svg {
  width: 48px;
  height: 48px;
  color: white;
}

.logo-title {
  font-size: var(--text-4xl);
  font-weight: var(--font-bold);
  margin-bottom: var(--spacing-2);
  letter-spacing: 1px;
}

.logo-subtitle {
  font-size: var(--text-lg);
  opacity: 0.9;
  font-weight: var(--font-normal);
}

/* 右侧表单区域 */
.form-section {
  width: 580px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-8);
  background: var(--bg-primary);
}

.form-box {
  width: 100%;
  max-width: 460px;
}

.form-header {
  text-align: center;
  margin-bottom: var(--spacing-8);
}

.form-header h2 {
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}

.form-header p {
  font-size: var(--text-base);
  color: var(--text-secondary);
}

/* 步骤指示器 */
.steps {
  margin-bottom: var(--spacing-10);
}

/* 表单 */
.form {
  margin-top: var(--spacing-6);
}

.form-label {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}

.form :deep(.el-form-item) {
  margin-bottom: var(--spacing-6);
}

.form :deep(.el-input__wrapper) {
  padding: var(--spacing-3) var(--spacing-4);
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-default) inset;
  transition: all var(--transition-base);
}

.form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary-300) inset;
}

.form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--primary-500) inset;
}

/* 验证码输入 */
.verify-code-input {
  display: flex;
  gap: var(--spacing-3);
}

.verify-code-input .el-input {
  flex: 1;
}

.verify-code-input .el-button {
  flex-shrink: 0;
  min-width: 120px;
}

/* 提交按钮 */
.submit-button {
  width: 100%;
  height: 48px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  border-radius: var(--radius-md);
  margin-top: var(--spacing-2);
}

/* 按钮组 */
.button-group {
  display: flex;
  gap: var(--spacing-3);
  margin-top: var(--spacing-2);
}

.button-group .el-button {
  flex: 1;
  height: 48px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  border-radius: var(--radius-md);
}

/* 成功内容 */
.success-content {
  padding: var(--spacing-8) 0;
}

/* 底部 */
.footer {
  text-align: center;
  margin-top: var(--spacing-6);
  font-size: var(--text-sm);
}

.footer-text {
  color: var(--text-secondary);
  margin-right: var(--spacing-2);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .decoration {
    display: none;
  }

  .form-section {
    width: 100%;
  }
}

@media (max-width: 640px) {
  .form-section {
    padding: var(--spacing-4);
  }

  .form-box {
    max-width: 100%;
  }

  .verify-code-input {
    flex-direction: column;
  }

  .verify-code-input .el-button {
    width: 100%;
  }
}
</style>
