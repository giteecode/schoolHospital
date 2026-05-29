<template>
  <el-dialog
    v-model="visible"
    title="查看评价"
    width="500px"
    @close="handleClose"
  >
    <div v-if="evaluation" class="evaluation-content">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="服务评分">
          <el-rate
            v-model="evaluation.serviceScore"
            disabled
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          />
          <span class="score-text">{{ evaluation.serviceScore }} 分</span>
        </el-descriptions-item>

        <el-descriptions-item label="环境评分">
          <el-rate
            v-model="evaluation.environmentScore"
            disabled
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          />
          <span class="score-text">{{ evaluation.environmentScore }} 分</span>
        </el-descriptions-item>

        <el-descriptions-item label="态度评分">
          <el-rate
            v-model="evaluation.attitudeScore"
            disabled
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          />
          <span class="score-text">{{ evaluation.attitudeScore }} 分</span>
        </el-descriptions-item>

        <el-descriptions-item label="评价内容">
          <div class="content-text">
            {{ evaluation.content || '无' }}
          </div>
        </el-descriptions-item>

        <el-descriptions-item label="评价时间">
          {{ evaluation.createTime }}
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <div v-else class="no-evaluation">
      <el-empty description="暂无评价数据" />
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button type="primary" @click="handleClose">关闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyEvaluation } from '@/api/evaluation'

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

const emit = defineEmits(['update:modelValue'])

const visible = ref(false)
const evaluation = ref(null)
const loading = ref(false)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    loadEvaluation()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const loadEvaluation = async () => {
  try {
    loading.value = true
    console.log('正在加载评价，预约ID:', props.appointmentId)
    const data = await getMyEvaluation(props.appointmentId)
    console.log('API返回的数据:', data)
    evaluation.value = data
    console.log('设置后的evaluation.value:', evaluation.value)
  } catch (error) {
    console.error('加载评价失败:', error)
    ElMessage.error('加载评价失败')
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  visible.value = false
}
</script>

<style scoped>
.evaluation-content {
  padding: 10px 0;
}

.score-text {
  margin-left: 10px;
  color: #606266;
  font-size: 14px;
}

.content-text {
  line-height: 1.6;
  color: #606266;
  white-space: pre-wrap;
  word-break: break-word;
}

.no-evaluation {
  padding: 40px 0;
}

.el-rate {
  display: inline-block;
  vertical-align: middle;
}
</style>
