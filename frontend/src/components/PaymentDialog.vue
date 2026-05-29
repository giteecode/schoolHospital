<template>
  <el-dialog
    v-model="visible"
    title="选择支付方式"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="payment-dialog">
      <div class="order-info">
        <h3>订单信息</h3>
        <div class="info-item">
          <span class="label">订单类型：</span>
          <span class="value">{{ orderTypeName }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单金额：</span>
          <span class="value amount">¥{{ amount }}</span>
        </div>
      </div>

      <div class="payment-methods">
        <h3>支付方式</h3>
        <el-radio-group v-model="paymentMethod" class="method-group">
          <el-radio :label="1" class="method-item">
            <div class="method-content">
              <el-icon :size="32" color="#1677FF">
                <CreditCard />
              </el-icon>
              <span class="method-name">支付宝支付</span>
            </div>
          </el-radio>
          <el-radio :label="2" class="method-item">
            <div class="method-content">
              <el-icon :size="32" color="#09BB07">
                <Wallet />
              </el-icon>
              <span class="method-name">微信支付（模拟）</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="paying" @click="handlePay">
        确认支付
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { CreditCard, Wallet } from '@element-plus/icons-vue'
import { createPayment, mockPayment } from '@/api/payment'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  orderType: {
    type: Number,
    required: true
  },
  relatedId: {
    type: Number,
    required: true
  },
  amount: {
    type: Number,
    required: true
  },
  subject: {
    type: String,
    default: ''
  },
  body: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const paymentMethod = ref(1) // 默认支付宝
const paying = ref(false)

watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const orderTypeName = computed(() => {
  const typeMap = {
    1: '挂号费',
    2: '药费',
    3: '检查费',
    4: '住院费'
  }
  return typeMap[props.orderType] || '未知'
})

const handleClose = () => {
  visible.value = false
}

const handlePay = async () => {
  try {
    paying.value = true

    // 创建支付订单
    const paymentData = {
      orderType: props.orderType,
      relatedId: props.relatedId,
      paymentMethod: paymentMethod.value,
      amount: props.amount,
      subject: props.subject || orderTypeName.value,
      body: props.body || `校医院${orderTypeName.value}支付`
    }

    const res = await createPayment(paymentData)
    const paymentInfo = res.data || res

    if (paymentMethod.value === 1) {
      // 支付宝支付
      if (paymentInfo.isSandbox && paymentInfo.paymentForm) {
        // 沙箱支付：提交支付表单
        const div = document.createElement('div')
        div.innerHTML = paymentInfo.paymentForm
        document.body.appendChild(div)
        const form = div.querySelector('form')
        if (form) {
          form.submit()
        }
      } else {
        // 模拟支付
        await handleMockPayment(paymentInfo.orderNo)
      }
    } else if (paymentMethod.value === 2) {
      // 微信支付（模拟）
      await handleMockPayment(paymentInfo.orderNo)
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error(error.message || '支付失败')
    paying.value = false
  }
}

const handleMockPayment = async (orderNo) => {
  try {
    await mockPayment({
      orderNo: orderNo,
      orderType: props.orderType
    })

    // 只在这里显示一次成功消息
    visible.value = false
    emit('success')
  } catch (error) {
    console.error('模拟支付失败:', error)
    ElMessage.error(error.message || '模拟支付失败')
  } finally {
    paying.value = false
  }
}
</script>

<style scoped>
.payment-dialog {
  padding: var(--spacing-4);
}

.order-info {
  margin-bottom: var(--spacing-6);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
}

.order-info h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-4);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-3);
  font-size: var(--text-base);
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  color: var(--text-secondary);
}

.info-item .value {
  color: var(--text-primary);
  font-weight: var(--font-medium);
}

.info-item .value.amount {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--danger-500);
}

.payment-methods h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-4);
}

.method-group {
  width: 100%;
}

.method-item {
  display: flex;
  align-items: center;
  width: 100%;
  padding: var(--spacing-4);
  margin-bottom: var(--spacing-3);
  border: 2px solid var(--border-color);
  border-radius: var(--radius-lg);
  transition: all var(--transition-base);
  cursor: pointer;
}

.method-item:hover {
  border-color: var(--primary-500);
  background: var(--primary-50);
}

.method-item.is-checked {
  border-color: var(--primary-500);
  background: var(--primary-50);
}

.method-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  width: 100%;
}

.method-name {
  font-size: var(--text-base);
  font-weight: var(--font-medium);
  color: var(--text-primary);
}
</style>
