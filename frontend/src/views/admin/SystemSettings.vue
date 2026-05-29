<template>
  <div class="system-settings">
    <el-card>
      <template #header>
        <span>系统设置</span>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本设置" name="basic">
          <el-form :model="basicForm" label-width="120px" style="max-width: 600px">
            <el-form-item label="系统名称">
              <el-input v-model="basicForm.systemName" />
            </el-form-item>
            <el-form-item label="系统Logo">
              <el-input v-model="basicForm.systemLogo" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="basicForm.contactPhone" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="basicForm.contactEmail" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveBasic">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="预约设置" name="appointment">
          <el-form :model="appointmentForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="提前预约天数">
              <el-input-number v-model="appointmentForm.advanceDays" :min="1" :max="30" />
              <span style="margin-left: 10px; color: #909399">天</span>
            </el-form-item>
            <el-form-item label="取消预约时限">
              <el-input-number v-model="appointmentForm.cancelHours" :min="1" :max="72" />
              <span style="margin-left: 10px; color: #909399">小时</span>
            </el-form-item>
            <el-form-item label="默认挂号费">
              <el-input-number v-model="appointmentForm.defaultFee" :min="0" :precision="2" />
              <span style="margin-left: 10px; color: #909399">元</span>
            </el-form-item>
            <el-form-item label="允许重复预约">
              <el-switch v-model="appointmentForm.allowDuplicate" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveAppointment">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="通知设置" name="notification">
          <el-form :model="notificationForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="短信通知">
              <el-switch v-model="notificationForm.smsEnabled" />
            </el-form-item>
            <el-form-item label="邮件通知">
              <el-switch v-model="notificationForm.emailEnabled" />
            </el-form-item>
            <el-form-item label="预约成功通知">
              <el-switch v-model="notificationForm.appointmentSuccess" />
            </el-form-item>
            <el-form-item label="预约取消通知">
              <el-switch v-model="notificationForm.appointmentCancel" />
            </el-form-item>
            <el-form-item label="就诊提醒">
              <el-switch v-model="notificationForm.visitReminder" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveNotification">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSystemConfig, saveSystemConfig } from '@/api/config'

const activeTab = ref('basic')

const basicForm = reactive({
  systemName: '校医院管理系统',
  systemLogo: '',
  contactPhone: '0571-12345678',
  contactEmail: 'hospital@example.com'
})

const appointmentForm = reactive({
  advanceDays: 7,
  cancelHours: 24,
  defaultFee: 10,
  allowDuplicate: false
})

const notificationForm = reactive({
  smsEnabled: true,
  emailEnabled: true,
  appointmentSuccess: true,
  appointmentCancel: true,
  visitReminder: true
})

// 加载配置
const loadConfig = async (configType, formData) => {
  try {
    const data = await getSystemConfig(configType)
    if (data && Object.keys(data).length > 0) {
      Object.assign(formData, data)
    }
  } catch (error) {
    console.error(`加载${configType}配置失败:`, error)
  }
}

// 保存基本设置
const handleSaveBasic = async () => {
  try {
    await saveSystemConfig('basic', basicForm)
    ElMessage.success('基本设置保存成功')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

// 保存预约设置
const handleSaveAppointment = async () => {
  try {
    await saveSystemConfig('appointment', appointmentForm)
    ElMessage.success('预约设置保存成功')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

// 保存通知设置
const handleSaveNotification = async () => {
  try {
    await saveSystemConfig('notification', notificationForm)
    ElMessage.success('通知设置保存成功')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

// 页面加载时获取配置
onMounted(() => {
  loadConfig('basic', basicForm)
  loadConfig('appointment', appointmentForm)
  loadConfig('notification', notificationForm)
})
</script>

<style scoped lang="scss">
.system-settings {
  padding: 20px;
}
</style>
