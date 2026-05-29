<template>
  <el-dialog
    v-model="visible"
    title="评价医生服务"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="服务评分" prop="serviceScore">
        <el-rate
          v-model="form.serviceScore"
          :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          show-text
          :texts="['非常差', '差', '一般', '好', '非常好']"
        />
      </el-form-item>

      <el-form-item label="环境评分" prop="environmentScore">
        <el-rate
          v-model="form.environmentScore"
          :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          show-text
          :texts="['非常差', '差', '一般', '好', '非常好']"
        />
      </el-form-item>

      <el-form-item label="态度评分" prop="attitudeScore">
        <el-rate
          v-model="form.attitudeScore"
          :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          show-text
          :texts="['非常差', '差', '一般', '好', '非常好']"
        />
      </el-form-item>

      <el-form-item label="评价内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          placeholder="请输入您的评价内容（选填，最多500字）"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          提交评价
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { submitEvaluation } from '@/api/evaluation'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  appointmentId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  serviceScore: 0,
  environmentScore: 0,
  attitudeScore: 0,
  content: ''
})

const rules = {
  serviceScore: [
    { required: true, message: '请选择服务评分', trigger: 'change' },
    { type: 'number', min: 1, max: 5, message: '评分范围为1-5分', trigger: 'change' }
  ],
  environmentScore: [
    { required: true, message: '请选择环境评分', trigger: 'change' },
    { type: 'number', min: 1, max: 5, message: '评分范围为1-5分', trigger: 'change' }
  ],
  attitudeScore: [
    { required: true, message: '请选择态度评分', trigger: 'change' },
    { type: 'number', min: 1, max: 5, message: '评分范围为1-5分', trigger: 'change' }
  ],
  content: [
    { max: 500, message: '评价内容不能超过500字', trigger: 'blur' }
  ]
}

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    resetForm()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const resetForm = () => {
  form.serviceScore = 0
  form.environmentScore = 0
  form.attitudeScore = 0
  form.content = ''
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleClose = () => {
  visible.value = false
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()

    submitting.value = true
    await submitEvaluation({
      appointmentId: props.appointmentId,
      serviceScore: form.serviceScore,
      environmentScore: form.environmentScore,
      attitudeScore: form.attitudeScore,
      content: form.content
    })

    visible.value = false
    emit('success')
  } catch (error) {
    if (error !== false) {
      console.error('提交评价失败:', error)
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.el-rate {
  height: 32px;
}
</style>
