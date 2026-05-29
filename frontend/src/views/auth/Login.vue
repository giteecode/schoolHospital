<template>
  <div class="login-container">
    <!-- 左侧装饰区域 -->
    <div class="login-decoration">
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
          <p class="logo-subtitle">School Hospital Management System</p>
        </div>

        <div class="feature-list">
          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="feature-text">
              <h3>在线预约挂号</h3>
              <p>便捷的预约服务，节省您的时间</p>
            </div>
          </div>

          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="feature-text">
              <h3>电子病历管理</h3>
              <p>安全可靠的病历存储与查询</p>
            </div>
          </div>

          <div class="feature-item">
            <div class="feature-icon">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="feature-text">
              <h3>AI 智能辅助</h3>
              <p>智能问诊，提供专业健康建议</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-section">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请选择您的身份登录系统</p>
        </div>

        <!-- 用户类型选择 -->
        <div class="user-type-selector">
          <div
            v-for="type in userTypes"
            :key="type.value"
            class="type-card"
            :class="{ active: activeTab === type.value }"
            @click="activeTab = type.value"
          >
            <div class="type-icon" :style="{ color: type.color }">
              <el-icon :size="24"><component :is="type.icon" /></el-icon>
            </div>
            <div class="type-label">{{ type.label }}</div>
          </div>
        </div>

        <!-- 登录表单 -->
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
        >
          <el-form-item prop="username">
            <div class="form-label">用户名</div>
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <div class="form-label">密码</div>
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false" @click="handleForgotPassword">忘记密码？</el-link>
          </div>

          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-button"
            @click="handleLogin"
          >
            <span v-if="!loading">登录</span>
            <span v-else>登录中...</span>
          </el-button>

          <div class="login-footer">
            <span class="footer-text">还没有账号？</span>
            <el-link type="primary" :underline="false" @click="goToRegister">
              立即注册
            </el-link>
          </div>
        </el-form>

        <!-- 快速登录提示 -->
        <div class="quick-login-hint">
          <el-divider>测试账号</el-divider>
          <div class="test-accounts">
            <el-tag size="small" effect="plain">患者: patient1 / 123456</el-tag>
            <el-tag size="small" effect="plain" type="success">医生: doctor1 / doctor123</el-tag>
            <el-tag size="small" effect="plain" type="warning">管理员: admin / admin123</el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Calendar, Document, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('patient')
const loading = ref(false)
const rememberMe = ref(false)
const loginFormRef = ref(null)

const userTypes = [
  { value: 'patient', label: '患者', icon: 'User', color: '#2196F3', userType: 1 },
  { value: 'doctor', label: '医生', icon: 'Avatar', color: '#4CAF50', userType: 2 },
  { value: 'admin', label: '管理员', icon: 'Setting', color: '#FF9800', userType: 3 }
]

const loginForm = reactive({
  username: '',
  password: '',
  userType: 1
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度为4-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
  ]
}

// 监听tab切换，更新userType
watch(activeTab, (newVal) => {
  const selectedType = userTypes.find(type => type.value === newVal)
  if (selectedType) {
    loginForm.userType = selectedType.userType
  }
})

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await userStore.login(loginForm)
      ElMessage.success('登录成功')

      // 根据用户类型跳转到不同页面
      if (loginForm.userType === 1) {
        router.push('/patient')
      } else if (loginForm.userType === 2) {
        router.push('/doctor')
      } else if (loginForm.userType === 3) {
        router.push('/admin')
      }
    } catch (error) {
      ElMessage.error(error.message || '登录失败')
    } finally {
      loading.value = false
    }
  })
}

// 跳转到注册页面
const goToRegister = () => {
  router.push('/register')
}

// 处理忘记密码
const handleForgotPassword = () => {
  router.push('/forgot-password')
}
</script>

<style scoped>
.login-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-secondary);
}

/* 左侧装饰区域 */
.login-decoration {
  flex: 1;
  background: url('/images/hospital-bg.jpg') center/cover no-repeat;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-16);
  position: relative;
  overflow: hidden;
}

.login-decoration::before {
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
}

.logo-section {
  text-align: center;
  margin-bottom: var(--spacing-16);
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

.feature-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-6);
  margin-top: var(--spacing-12);
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-4);
  padding: var(--spacing-6);
  background: rgba(255, 255, 255, 0.1);
  border-radius: var(--radius-lg);
  backdrop-filter: blur(10px);
  transition: all var(--transition-base);
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateX(8px);
}

.feature-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.feature-text h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  margin-bottom: var(--spacing-1);
}

.feature-text p {
  font-size: var(--text-sm);
  opacity: 0.9;
  line-height: var(--leading-relaxed);
}

/* 右侧登录表单区域 */
.login-form-section {
  width: 580px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-8);
  background: var(--bg-primary);
}

.login-box {
  width: 100%;
  max-width: 460px;
}

.login-header {
  text-align: center;
  margin-bottom: var(--spacing-10);
}

.login-header h2 {
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}

.login-header p {
  font-size: var(--text-base);
  color: var(--text-secondary);
}

/* 用户类型选择器 */
.user-type-selector {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-3);
  margin-bottom: var(--spacing-8);
}

.type-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border: 2px solid transparent;
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);
}

.type-card:hover {
  background: var(--primary-50);
  border-color: var(--primary-200);
}

.type-card.active {
  background: var(--primary-50);
  border-color: var(--primary-500);
  box-shadow: var(--shadow-md);
}

.type-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: var(--radius-lg);
  transition: all var(--transition-base);
}

.type-card.active .type-icon {
  transform: scale(1.1);
}

.type-label {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
}

/* 登录表单 */
.login-form {
  margin-top: var(--spacing-6);
}

.form-label {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}

.login-form :deep(.el-form-item) {
  margin-bottom: var(--spacing-6);
}

.login-form :deep(.el-input__wrapper) {
  padding: var(--spacing-3) var(--spacing-4);
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-default) inset;
  transition: all var(--transition-base);
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary-300) inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--primary-500) inset;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-6);
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  border-radius: var(--radius-md);
  margin-top: var(--spacing-2);
}

.login-footer {
  text-align: center;
  margin-top: var(--spacing-6);
  font-size: var(--text-sm);
}

.footer-text {
  color: var(--text-secondary);
  margin-right: var(--spacing-2);
}

/* 快速登录提示 */
.quick-login-hint {
  margin-top: var(--spacing-10);
  padding-top: var(--spacing-6);
}

.quick-login-hint :deep(.el-divider__text) {
  background-color: var(--bg-primary);
  color: var(--text-tertiary);
  font-size: var(--text-xs);
}

.test-accounts {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2);
  margin-top: var(--spacing-4);
}

.test-accounts :deep(.el-tag) {
  justify-content: flex-start;
  font-size: var(--text-xs);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .login-decoration {
    display: none;
  }

  .login-form-section {
    width: 100%;
  }
}

@media (max-width: 640px) {
  .login-form-section {
    padding: var(--spacing-4);
  }

  .login-box {
    max-width: 100%;
  }

  .user-type-selector {
    grid-template-columns: 1fr;
  }

  .type-card {
    flex-direction: row;
    justify-content: flex-start;
  }
}
</style>
