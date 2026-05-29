<template>
  <div class="doctor-workbench">
    <!-- 顶部统计卡片 -->
    <div class="stats-grid">
      <div
        v-for="stat in statistics"
        :key="stat.id"
        class="stat-card"
        :style="{ borderLeftColor: stat.color }"
      >
        <div class="stat-icon" :style="{ background: stat.background, color: stat.color }">
          <el-icon :size="28"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-trend" :class="stat.trendType">
            <el-icon><component :is="stat.trendIcon" /></el-icon>
            <span>{{ stat.trend }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧：今日排班和待诊队列 -->
      <div class="content-left">
        <!-- 今日排班 -->
        <div class="section-card">
          <div class="section-header">
            <div class="header-left">
              <el-icon :size="20" color="#2196F3"><Clock /></el-icon>
              <h2>今日排班</h2>
            </div>
            <el-tag type="success">在岗</el-tag>
          </div>

          <div class="schedule-info">
            <div class="schedule-item">
              <div class="schedule-label">科室</div>
              <div class="schedule-value">{{ doctorInfo.department }}</div>
            </div>
            <div class="schedule-item">
              <div class="schedule-label">时间段</div>
              <div class="schedule-value">{{ doctorInfo.workTime }}</div>
            </div>
<!--            <div class="schedule-item">-->
<!--              <div class="schedule-label">诊室</div>-->
<!--              <div class="schedule-value">{{ doctorInfo.room }}</div>-->
<!--            </div>-->
            <div class="schedule-item">
              <div class="schedule-label">预约人数</div>
              <div class="schedule-value">{{ doctorInfo.appointmentCount }} 人</div>
            </div>
          </div>

          <div class="schedule-actions">
            <el-button type="primary" size="large" @click="startConsultation">
              <el-icon><VideoPlay /></el-icon>
              开始接诊
            </el-button>
            <el-button size="large" @click="viewSchedule">
              <el-icon><Calendar /></el-icon>
              查看排班
            </el-button>
          </div>
        </div>

        <!-- 待诊队列 -->
        <div class="section-card">
          <div class="section-header">
            <div class="header-left">
              <el-icon :size="20" color="#FF9800"><User /></el-icon>
              <h2>待诊队列</h2>
              <el-badge :value="waitingQueue.length" type="warning" />
            </div>
            <el-button text type="primary" @click="refreshQueue">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>

          <div v-if="waitingQueue.length > 0" class="queue-list">
            <div
              v-for="(patient, index) in waitingQueue"
              :key="patient.id"
              class="queue-item"
              @click="handlePatientClick(patient)"
            >
              <div class="queue-number">{{ index + 1 }}</div>
              <div class="queue-avatar">
                <el-avatar :size="48" :src="patient.avatar">{{ patient.name.charAt(0) }}</el-avatar>
              </div>
              <div class="queue-info">
                <div class="patient-name">
                  {{ patient.name }}
                  <el-tag v-if="patient.isFirst" size="small" type="warning">初诊</el-tag>
                </div>
                <div class="patient-meta">
                  <span>{{ patient.age }}岁 · {{ patient.gender }}</span>
                  <span>预约时间：{{ patient.appointmentTime }}</span>
                </div>
                <div class="patient-complaint">主诉：{{ patient.complaint }}</div>
              </div>
              <div class="queue-actions">
                <el-button type="primary" size="small" @click.stop="callPatient(patient)">
                  呼叫
                </el-button>
                <el-button size="small" @click.stop="viewHistory(patient)">
                  病历
                </el-button>
              </div>
            </div>
          </div>

          <div v-else class="empty-state">
            <el-icon :size="64" color="#BDBDBD"><Finished /></el-icon>
            <p>暂无待诊患者</p>
          </div>
        </div>
      </div>

      <!-- 右侧：快捷功能和今日数据 -->
      <div class="content-right">
        <!-- 快捷功能 -->
<!--        <div class="section-card">-->
<!--          <div class="section-header">-->
<!--            <div class="header-left">-->
<!--              <el-icon :size="20" color="#4CAF50"><Grid /></el-icon>-->
<!--              <h2>快捷功能</h2>-->
<!--            </div>-->
<!--          </div>-->

<!--          <div class="quick-functions">-->
<!--            <div-->
<!--              v-for="func in quickFunctions"-->
<!--              :key="func.id"-->
<!--              class="function-item"-->
<!--              @click="handleFunction(func.action)"-->
<!--            >-->
<!--              <div class="function-icon" :style="{ background: func.background, color: func.color }">-->
<!--                <el-icon :size="24"><component :is="func.icon" /></el-icon>-->
<!--              </div>-->
<!--              <div class="function-label">{{ func.label }}</div>-->
<!--            </div>-->
<!--          </div>-->
<!--        </div>-->

        <!-- 今日数据 -->
        <div class="section-card">
          <div class="section-header">
            <div class="header-left">
              <el-icon :size="20" color="#9C27B0"><TrendCharts /></el-icon>
              <h2>今日数据</h2>
            </div>
          </div>

          <div class="data-chart">
            <div class="chart-item">
              <div class="chart-label">接诊进度</div>
              <el-progress
                :percentage="consultationProgress"
                :color="progressColor"
                :stroke-width="12"
              />
              <div class="chart-value">{{ completedCount }}/{{ totalCount }}</div>
            </div>

            <div class="data-list">
              <div class="data-item">
                <span class="data-label">开具处方</span>
                <span class="data-value">{{ prescriptionCount }} 份</span>
              </div>
              <div class="data-item">
                <span class="data-label">检查申请</span>
                <span class="data-value">{{ examinationCount }} 项</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 最近病历 -->
<!--        <div class="section-card">-->
<!--          <div class="section-header">-->
<!--            <div class="header-left">-->
<!--              <el-icon :size="20" color="#F44336"><Document /></el-icon>-->
<!--              <h2>最近病历</h2>-->
<!--            </div>-->
<!--            <el-link type="primary" :underline="false">-->
<!--              查看全部 <el-icon><ArrowRight /></el-icon>-->
<!--            </el-link>-->
<!--          </div>-->

<!--          <div class="record-list">-->
<!--            <div-->
<!--              v-for="record in recentRecords"-->
<!--              :key="record.id"-->
<!--              class="record-item"-->
<!--              @click="viewRecord(record)"-->
<!--            >-->
<!--              <div class="record-avatar">-->
<!--                <el-avatar :size="40">{{ record.patientName.charAt(0) }}</el-avatar>-->
<!--              </div>-->
<!--              <div class="record-info">-->
<!--                <div class="record-name">{{ record.patientName }}</div>-->
<!--                <div class="record-diagnosis">{{ record.diagnosis }}</div>-->
<!--                <div class="record-time">{{ record.time }}</div>-->
<!--              </div>-->
<!--              <el-icon class="record-arrow"><ArrowRight /></el-icon>-->
<!--            </div>-->
<!--          </div>-->
<!--        </div>-->
      </div>
    </div>

    <!-- 接诊弹窗 -->
    <ConsultationDialog
      v-model="consultationVisible"
      :appointment-id="currentAppointmentId"
      @success="handleConsultationSuccess"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  Clock,
  User,
  Document,
  Calendar,
  VideoPlay,
  Refresh,
  Finished,
  Grid,
  TrendCharts,
  ArrowRight,
  Top,
  Bottom,
  Minus
} from '@element-plus/icons-vue'
import { getWorkbenchStatistics, getWaitingQueue, getRecentRecords, startConsultation as startConsultationApi } from '@/api/workbench'
import { getDoctorScheduleByDateRange } from '@/api/schedule'
import { getDoctorSatisfaction } from '@/api/evaluation'
import { useRouter } from 'vue-router'
import ConsultationDialog from '@/views/doctor/ConsultationDialog.vue'

const userStore = useUserStore()
const router = useRouter()

// 医生信息
const doctorInfo = ref({
  name: userStore.userInfo?.realName || '医生',
  department: userStore.userInfo?.departmentName || '未知科室',
  workTime: '暂无排班',
  room: '暂无',
  appointmentCount: 0
})

// 统计数据
const statistics = ref([
  {
    id: 1,
    label: '今日预约',
    value: '0',
    // trend: '较昨日 +0',
    trendType: 'normal',
    trendIcon: 'Minus',
    icon: 'Calendar',
    color: '#2196F3',
    background: '#E3F2FD'
  },
  {
    id: 2,
    label: '已接诊',
    value: '0',
    trend: '进行中',
    trendType: 'normal',
    trendIcon: 'Minus',
    icon: 'Checked',
    color: '#4CAF50',
    background: '#E8F5E9'
  },
  {
    id: 3,
    label: '待接诊',
    value: '0',
    // trend: '较昨日 +0',
    trendType: 'normal',
    trendIcon: 'Minus',
    icon: 'Clock',
    color: '#FF9800',
    background: '#FFF3E0'
  },
  {
    id: 4,
    label: '患者评分',
    value: '98%',
    trend: '较上周 +2%',
    trendType: 'up',
    trendIcon: 'Top',
    icon: 'Star',
    color: '#9C27B0',
    background: '#F3E5F5'
  }
])

// 待诊队列
const waitingQueue = ref([])

// 接诊弹窗控制
const consultationVisible = ref(false)
const currentAppointmentId = ref(null)

// 加载待诊队列
const loadQueue = async () => {
  try {
    const data = await getWaitingQueue()
    // 确保data是数组
    const queueData = Array.isArray(data) ? data : (data?.records || data?.list || [])

    waitingQueue.value = queueData.map(item => ({
      id: item.appointmentId || item.id,
      name: item.patientName,
      age: item.patientAge || 0,
      gender: item.patientGender || '未知',
      appointmentTime: item.appointmentTime || item.timeSlotName || '未知',
      complaint: item.symptomDescription || '无主诉',
      isFirst: item.isFirstVisit || false,
      avatar: item.patientAvatar || item.avatar || ''
    }))

    // 更新统计数据
    statistics.value[2].value = String(waitingQueue.value.length)
  } catch (error) {
    console.error('加载队列失败:', error)
    waitingQueue.value = []
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await getWorkbenchStatistics()
    const stats = data
    if (stats) {
      // 更新统计卡片
      statistics.value[0].value = String(stats.todayPatients || 0)
      statistics.value[1].value = String(stats.completedToday || 0)
      statistics.value[2].value = String(stats.waitingPatients || 0)

      // 更新今日数据
      completedCount.value = stats.completedToday || 0
      totalCount.value = stats.todayPatients || 0
      prescriptionCount.value = stats.totalPrescriptions || 0
      examinationCount.value = stats.totalExaminations || 0

      // 更新医生信息中的预约人数
      doctorInfo.value.appointmentCount = stats.todayPatients || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载今日排班信息
const loadTodaySchedule = async () => {
  try {
    // 获取医生ID
    const doctorId = userStore.userInfo?.doctorId
    if (!doctorId) {
      console.warn('未找到医生ID，userInfo:', userStore.userInfo)
      return
    }

    const today = new Date().toISOString().split('T')[0]
    const data = await getDoctorScheduleByDateRange(doctorId, today, today)
    const schedules = data

    if (schedules && schedules.length > 0) {
      const todaySchedule = schedules[0]

      // 设置时间段
      const timeSlotMap = {
        1: '上午 (08:00-12:00)',
        2: '下午 (14:00-18:00)',
        3: '晚上 (18:00-21:00)'
      }
      doctorInfo.value.workTime = timeSlotMap[todaySchedule.timeSlot] || '未知时段'

      // 设置诊室
      doctorInfo.value.room = todaySchedule.room || '未分配'
    } else {
      doctorInfo.value.workTime = '今日无排班'
      doctorInfo.value.room = '-'
    }
  } catch (error) {
    console.error('加载排班信息失败:', error)
    doctorInfo.value.workTime = '加载失败'
    doctorInfo.value.room = '-'
  }
}

// 加载最近病历
const loadRecentRecords = async () => {
  try {
    const data = await getRecentRecords({ limit: 3 })
    if (data && data.length > 0) {
      recentRecords.value = data.map(item => ({
        id: item.id,
        patientName: item.patientName,
        diagnosis: item.diagnosis || '暂无诊断',
        time: formatTime(item.visitDate)
      }))
    }
  } catch (error) {
    console.error('加载最近病历失败:', error)
  }
}

// 加载患者满意度
const loadSatisfaction = async () => {
  try {
    console.log('正在加载满意度数据...')
    const data = await getDoctorSatisfaction()
    console.log('满意度API返回:', data)
    if (data) {
      // 更新满意度统计卡片
      const satisfactionRate = data.satisfactionRate || 0
      statistics.value[3].value = `${Math.round(satisfactionRate)}%`

      // 如果有评价数据，显示评价数量
      if (data.evaluationCount > 0) {
        statistics.value[3].trend = `共 ${data.evaluationCount} 条评价`
      } else {
        statistics.value[3].trend = '暂无评价'
      }
    }
  } catch (error) {
    console.error('加载满意度数据失败:', error)
    statistics.value[3].value = '0%'
    statistics.value[3].trend = '暂无评价'
  }
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const hours = Math.floor(diff / (1000 * 60 * 60))

  if (hours < 1) return '刚刚'
  if (hours < 24) return `${hours}小时前`
  if (hours < 48) return '昨天'
  return date.toLocaleDateString()
}

// 快捷功能
const quickFunctions = ref([
  { id: 1, label: '开处方', icon: 'Document', action: 'prescription', color: '#2196F3', background: '#E3F2FD' },
  { id: 2, label: '检查申请', icon: 'DocumentChecked', action: 'examination', color: '#4CAF50', background: '#E8F5E9' },
  { id: 3, label: '病历模板', icon: 'Tickets', action: 'template', color: '#FF9800', background: '#FFF3E0' },
  { id: 4, label: '患者档案', icon: 'User', action: 'patient', color: '#9C27B0', background: '#F3E5F5' },
  { id: 5, label: '统计报表', icon: 'DataAnalysis', action: 'report', color: '#F44336', background: '#FFEBEE' },
  { id: 6, label: '系统设置', icon: 'Setting', action: 'settings', color: '#607D8B', background: '#ECEFF1' }
])

// 今日数据
const completedCount = ref(0)
const totalCount = ref(0)
const prescriptionCount = ref(0)
const examinationCount = ref(0)

const consultationProgress = computed(() => {
  if (totalCount.value === 0) return 0
  return Math.round((completedCount.value / totalCount.value) * 100)
})

const progressColor = computed(() => {
  const progress = consultationProgress.value
  if (progress < 50) return '#FF9800'
  if (progress < 80) return '#2196F3'
  return '#4CAF50'
})

// 最近病历
const recentRecords = ref([])

// 开始接诊
const startConsultation = () => {
  if (waitingQueue.value.length === 0) {
    ElMessage.warning('暂无待诊患者')
    return
  }
  ElMessage.success('开始接诊')
}

// 刷新队列
const refreshQueue = async () => {
  await loadQueue()
  await loadStats()
  await loadTodaySchedule()
  await loadRecentRecords()
  await loadSatisfaction()
  ElMessage.success('队列已刷新')
}

// 处理患者点击
const handlePatientClick = (patient) => {
  console.log('查看患者详情:', patient)
  ElMessage.info('患者详情功能开发中')
}

// 呼叫患者
const callPatient = async (patient) => {
  try {
    await startConsultationApi(patient.id)
    ElMessage.success(`正在呼叫 ${patient.name}`)
    // 打开接诊弹窗
    currentAppointmentId.value = patient.id
    consultationVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '呼叫失败')
  }
}

// 查看病历
const viewHistory = (patient) => {
  // 跳转到病历管理页面，并传递患者ID作为查询参数
  router.push({
    path: '/doctor/medical-records',
    query: { patientId: patient.id }
  })
}

// 接诊成功回调
const handleConsultationSuccess = () => {
  consultationVisible.value = false
  ElMessage.success('接诊完成')
  loadQueue()
  loadStats()
}

// 处理快捷功能
const handleFunction = (action) => {
  ElMessage.info(`功能：${action} 开发中`)
}

// 查看病历详情
const viewRecord = (record) => {
  console.log('查看病历:', record)
  ElMessage.info('病历详情功能开发中')
}

// 查看排班
const viewSchedule = () => {
  router.push('/doctor/schedule')
}

// 页面加载时获取数据
onMounted(() => {
  loadQueue()
  loadStats()
  loadTodaySchedule()
  loadRecentRecords()
  loadSatisfaction()
})
</script>

<style scoped>
.doctor-workbench {
  padding: var(--spacing-6);
  max-width: 1600px;
  margin: 0 auto;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-6);
}

.stat-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-5);
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  border-left: 4px solid;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-1);
}

.stat-value {
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-1);
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--text-xs);
}

.stat-trend.up {
  color: var(--success-600);
}

.stat-trend.down {
  color: var(--error-600);
}

.stat-trend.normal {
  color: var(--text-tertiary);
}

/* 主要内容区域 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: var(--spacing-6);
}

.content-left,
.content-right {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-6);
}

/* 区块卡片 */
.section-card {
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  padding: var(--spacing-6);
  box-shadow: var(--shadow-sm);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-5);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.header-left h2 {
  font-size: var(--text-xl);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
}

/* 排班信息 */
.schedule-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-6);
  padding: var(--spacing-5);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
}

.schedule-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1);
}

.schedule-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.schedule-value {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
}

.schedule-actions {
  display: flex;
  gap: var(--spacing-3);
}

.schedule-actions .el-button {
  flex: 1;
}

/* 队列列表 */
.queue-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-3);
}

.queue-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
}

.queue-item:hover {
  background: var(--primary-50);
  box-shadow: var(--shadow-sm);
}

.queue-number {
  width: 32px;
  height: 32px;
  background: var(--primary-500);
  color: white;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: var(--font-bold);
  flex-shrink: 0;
}

.queue-avatar {
  flex-shrink: 0;
}

.queue-info {
  flex: 1;
  min-width: 0;
}

.patient-name {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-1);
}

.patient-meta {
  display: flex;
  gap: var(--spacing-3);
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-1);
}

.patient-complaint {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

.queue-actions {
  display: flex;
  gap: var(--spacing-2);
  flex-shrink: 0;
}

/* 快捷功能 */
.quick-functions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-3);
}

.function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
}

.function-item:hover {
  background: var(--primary-50);
  transform: translateY(-2px);
}

.function-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.function-label {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
}

/* 数据图表 */
.data-chart {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-6);
}

.chart-item {
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
}

.chart-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-3);
}

.chart-value {
  text-align: center;
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-top: var(--spacing-2);
}

.data-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-3);
}

.data-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-3);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
}

.data-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.data-value {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
}

/* 病历列表 */
.record-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-3);
}

.record-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
}

.record-item:hover {
  background: var(--primary-50);
}

.record-avatar {
  flex-shrink: 0;
}

.record-info {
  flex: 1;
  min-width: 0;
}

.record-name {
  font-size: var(--text-base);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  margin-bottom: var(--spacing-1);
}

.record-diagnosis {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-1);
}

.record-time {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}

.record-arrow {
  color: var(--text-tertiary);
  flex-shrink: 0;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-16) var(--spacing-4);
  text-align: center;
}

.empty-state p {
  font-size: var(--text-base);
  color: var(--text-secondary);
  margin-top: var(--spacing-4);
}

/* 响应式设计 */
@media (max-width: 1400px) {
  .main-content {
    grid-template-columns: 1fr;
  }

  .content-right {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-6);
  }
}

@media (max-width: 768px) {
  .doctor-workbench {
    padding: var(--spacing-4);
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .content-right {
    grid-template-columns: 1fr;
  }

  .schedule-info {
    grid-template-columns: 1fr;
  }

  .quick-functions {
    grid-template-columns: repeat(2, 1fr);
  }

  .queue-actions {
    flex-direction: column;
  }
}
</style>
