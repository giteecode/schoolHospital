<template>
  <div class="payment-result">
    <div class="result-container">
      <div v-if="loading" class="loading-section">
        <el-icon class="is-loading" :size="60">
          <Loading />
        </el-icon>
        <p>正在查询支付结果...</p>
      </div>

      <div v-else-if="paymentSuccess" class="success-section">
        <el-icon class="success-icon" :size="80">
          <CircleCheck />
        </el-icon>
        <h1>支付成功</h1>
        <p class="success-message">您的订单已支付成功</p>

        <div class="order-info">
          <div class="info-item">
            <span class="label">订单编号：</span>
            <span class="value">{{ paymentInfo.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">订单类型：</span>
            <span class="value">{{ getOrderTypeName(paymentInfo.orderType) }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付金额：</span>
            <span class="value amount">¥{{ paymentInfo.amount }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付方式：</span>
            <span class="value">{{ paymentInfo.paymentMethodName }}</span>
          </div>
          <div class="info-item">
            <span class="label">支付时间：</span>
            <span class="value">{{ formatDateTime(paymentInfo.payTime) }}</span>
          </div>
          <div v-if="paymentInfo.transactionNo" class="info-item">
            <span class="label">交易号：</span>
            <span class="value">{{ paymentInfo.transactionNo }}</span>
          </div>
        </div>

        <div class="action-buttons">
          <el-button type="primary" size="large" @click="goToList">
            查看记录
          </el-button>
          <el-button size="large" @click="goToHome">
            返回首页
          </el-button>
        </div>
      </div>

      <div v-else class="fail-section">
        <el-icon class="fail-icon" :size="80">
          <CircleClose />
        </el-icon>
        <h1>支付失败</h1>
        <p class="fail-message">{{ errorMessage || '支付过程中出现问题，请稍后重试' }}</p>

        <div class="action-buttons">
          <el-button type="primary" size="large" @click="retryPayment">
            重新支付
          </el-button>
          <el-button size="large" @click="goToHome">
            返回首页
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { alipayReturn } from '@/api/payment'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const paymentSuccess = ref(false)
const paymentInfo = ref({})
const errorMessage = ref('')

onMounted(() => {
  checkPaymentResult()
})

const checkPaymentResult = async () => {
  try {
    loading.value = true

    // 从URL参数获取订单信息
    const { out_trade_no, trade_no, orderType } = route.query

    if (!out_trade_no || !orderType) {
      errorMessage.value = '缺少订单信息'
      paymentSuccess.value = false
      return
    }

    // 调用支付宝同步回调接口（不需要登录，即使签名验证失败也会返回订单状态）
    const res = await alipayReturn(route.query)
    const data = res.data || res

    if (data.paymentStatus === 1) {
      // 支付成功
      paymentSuccess.value = true
      paymentInfo.value = data
    } else {
      // 支付失败或待支付
      paymentSuccess.value = false
      errorMessage.value = data.message || '支付未完成，请稍后查看订单状态'
    }
  } catch (error) {
    console.error('查询支付结果失败:', error)
    paymentSuccess.value = false
    errorMessage.value = error.message || '查询支付结果失败，请返回订单列表查看'
  } finally {
    loading.value = false
  }
}

const getOrderTypeName = (orderType) => {
  const typeMap = {
    1: '挂号费',
    2: '药费',
    3: '检查费',
    4: '住院费'
  }
  return typeMap[orderType] || '未知'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ')
}

const goToList = () => {
  const orderType = paymentInfo.value.orderType
  if (orderType === 1) {
    router.push({ name: 'MyAppointments' })
  } else if (orderType === 2) {
    router.push({ name: 'PatientMyPrescriptions' })
  } else if (orderType === 3) {
    router.push({ name: 'PatientMyExaminations' })
  } else if (orderType === 4) {
    router.push({ name: 'MyIsolationHistory' })
  } else {
    router.push({ name: 'PatientHome' })
  }
}

const goToHome = () => {
  router.push({ name: 'PatientHome' })
}

const retryPayment = () => {
  router.back()
}
</script>

<style scoped>
.payment-result {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  padding: var(--spacing-6);
}

.result-container {
  max-width: 600px;
  width: 100%;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: var(--spacing-8);
  box-shadow: var(--shadow-lg);
  text-align: center;
}

.loading-section {
  padding: var(--spacing-8) 0;
}

.loading-section .el-icon {
  color: var(--primary-500);
  margin-bottom: var(--spacing-4);
}

.loading-section p {
  font-size: var(--text-lg);
  color: var(--text-secondary);
}

.success-section,
.fail-section {
  padding: var(--spacing-4) 0;
}

.success-icon {
  color: var(--success-500);
  margin-bottom: var(--spacing-4);
}

.fail-icon {
  color: var(--danger-500);
  margin-bottom: var(--spacing-4);
}

h1 {
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-3);
}

.success-message,
.fail-message {
  font-size: var(--text-lg);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-6);
}

.order-info {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: var(--spacing-6);
  margin-bottom: var(--spacing-6);
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-3) 0;
  border-bottom: 1px solid var(--border-color);
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  font-size: var(--text-base);
  color: var(--text-secondary);
}

.info-item .value {
  font-size: var(--text-base);
  color: var(--text-primary);
  font-weight: var(--font-medium);
}

.info-item .value.amount {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--danger-500);
}

.action-buttons {
  display: flex;
  gap: var(--spacing-4);
  justify-content: center;
}

@media (max-width: 768px) {
  .result-container {
    padding: var(--spacing-6);
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons .el-button {
    width: 100%;
  }
}
</style>
