<template>
  <div class="my-medical-records">
    <div class="page-header">
      <h1>我的病历</h1>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索医生姓名或诊断"
        clearable
        style="width: 300px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-date-picker
        v-model="searchForm.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 260px !important; max-width: 260px"
        size="default"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 病历列表 -->
    <div v-loading="loading" class="records-container">
      <el-empty v-if="!loading && recordList.length === 0" description="暂无病历记录" />

      <div v-else class="records-grid">
        <div
          v-for="record in recordList"
          :key="record.id"
          class="record-card"
          @click="viewDetail(record)"
        >
          <div class="card-header">
            <div class="record-info">
              <h3>{{ record.diagnosis || '未填写诊断' }}</h3>
              <el-tag :type="record.recordStatus === 0 ? 'info' : 'success'" size="small">
                {{ record.recordStatusName }}
              </el-tag>
            </div>
            <div class="record-no">{{ record.recordNo }}</div>
          </div>

          <div class="card-body">
            <div class="info-row">
              <el-icon><User /></el-icon>
              <span class="label">医生：</span>
              <span class="value">{{ record.doctorName }}</span>
            </div>
            <div class="info-row">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="label">科室：</span>
              <span class="value">{{ record.departmentName }}</span>
            </div>
            <div class="info-row">
              <el-icon><Calendar /></el-icon>
              <span class="label">就诊时间：</span>
              <span class="value">{{ record.visitDate }}</span>
            </div>
            <div v-if="record.chiefComplaint" class="info-row complaint">
              <el-icon><Document /></el-icon>
              <span class="label">主诉：</span>
              <span class="value">{{ record.chiefComplaint }}</span>
            </div>
          </div>

          <div class="card-footer">
            <el-button type="primary" link @click.stop="viewDetail(record)">
              <el-icon><View /></el-icon>
              查看详情
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="recordList.length > 0" class="pagination">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[6, 12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 病历详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="病历详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentRecord" class="record-detail">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="病历编号">{{ currentRecord.recordNo }}</el-descriptions-item>
            <el-descriptions-item label="就诊时间">{{ currentRecord.visitDate }}</el-descriptions-item>
            <el-descriptions-item label="医生姓名">{{ currentRecord.doctorName }}</el-descriptions-item>
            <el-descriptions-item label="科室">{{ currentRecord.departmentName }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentRecord.recordStatus === 0 ? 'info' : 'success'">
                {{ currentRecord.recordStatusName }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h3>病历内容</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="主诉">
              {{ currentRecord.chiefComplaint || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="现病史">
              {{ currentRecord.presentIllness || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="既往史">
              {{ currentRecord.pastHistory || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="过敏史">
              {{ currentRecord.allergyHistory || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="体格检查">
              {{ currentRecord.physicalExamination || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="诊断">
              {{ currentRecord.diagnosis || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="治疗方案">
              {{ currentRecord.treatmentPlan || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="医嘱">
              {{ currentRecord.doctorAdvice || '无' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 关联处方 -->
        <div v-if="currentRecord.prescriptions && currentRecord.prescriptions.length > 0" class="detail-section">
          <h3>关联处方</h3>
          <el-table :data="currentRecord.prescriptions" border>
            <el-table-column prop="prescriptionNo" label="处方编号" width="150" />
            <el-table-column prop="prescriptionTypeName" label="处方类型" width="100" />
            <el-table-column prop="totalAmount" label="总金额" width="120">
              <template #default="{ row }">
                ¥{{ row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="statusName" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPrescriptionStatusType(row.status)">
                  {{ row.statusName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="开具时间" width="180" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewPrescription(row)">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="printRecord">
          <el-icon><Printer /></el-icon>
          打印
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  User,
  OfficeBuilding,
  Calendar,
  Document,
  View,
  Printer
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getPatientMedicalRecords, getMedicalRecordDetail } from '@/api/medicalRecord'

const router = useRouter()
const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  keyword: '',
  dateRange: []
})

// 病历列表
const loading = ref(false)
const recordList = ref([])

// 分页
const pagination = reactive({
  page: 1,
  size: 6,
  total: 0
})

// 详情对话框
const detailVisible = ref(false)
const currentRecord = ref(null)

// 加载病历列表
const loadRecords = async () => {
  loading.value = true
  try {
    // 获取当前登录患者的ID
    const patientId = userStore.userInfo?.userId || userStore.userInfo?.id

    console.log('当前用户信息:', userStore.userInfo)
    console.log('患者ID:', patientId)

    if (!patientId) {
      ElMessage.error('未获取到用户信息，请重新登录')
      return
    }

    const data = await getPatientMedicalRecords(patientId)
    // 后端返回的是数组，前端进行筛选和分页
    let filteredData = Array.isArray(data) ? data : []

    // 关键词筛选
    if (searchForm.keyword) {
      const keyword = searchForm.keyword.toLowerCase()
      filteredData = filteredData.filter(record =>
        record.doctorName?.toLowerCase().includes(keyword) ||
        record.diagnosis?.toLowerCase().includes(keyword)
      )
    }

    // 日期筛选
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      const [startDate, endDate] = searchForm.dateRange
      filteredData = filteredData.filter(record => {
        const visitDate = new Date(record.visitDate)
        return visitDate >= new Date(startDate) && visitDate <= new Date(endDate)
      })
    }

    // 前端分页
    pagination.total = filteredData.length
    const start = (pagination.page - 1) * pagination.size
    const end = start + pagination.size
    recordList.value = filteredData.slice(start, end)
  } catch (error) {
    console.error('加载病历列表失败:', error)
    ElMessage.error(error.message || '加载病历列表失败')
    recordList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadRecords()
}

// 页码改变
const handlePageChange = () => {
  loadRecords()
}

// 每页数量改变
const handleSizeChange = () => {
  pagination.page = 1
  loadRecords()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.dateRange = []
  handleSearch()
}

// 查看详情
const viewDetail = async (record) => {
  try {
    currentRecord.value = await getMedicalRecordDetail(record.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '加载病历详情失败')
  }
}

// 查看处方
const viewPrescription = (prescription) => {
  router.push({
    name: 'PatientMyPrescriptions',
    query: { prescriptionId: prescription.id }
  })
}

// 获取处方状态类型
const getPrescriptionStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info'
  }
  return typeMap[status] || 'info'
}

// 打印病历
const printRecord = () => {
  ElMessage.info('打印功能开发中...')
}

// 页面加载
onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.my-medical-records {
  padding: var(--spacing-6);
  min-height: 100vh;
  background: var(--bg-secondary);
}

.page-header {
  margin-bottom: var(--spacing-6);
}

.page-header h1 {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
}

.search-bar {
  display: flex;
  gap: var(--spacing-3);
  margin-bottom: var(--spacing-6);
  padding: var(--spacing-4);
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.records-container {
  min-height: 400px;
}

.records-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: var(--spacing-5);
  margin-bottom: var(--spacing-6);
}

.record-card {
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  padding: var(--spacing-5);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.record-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: var(--color-primary);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-4);
  padding-bottom: var(--spacing-3);
  border-bottom: 1px solid var(--border-color);
}

.record-info h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}

.record-no {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
  font-family: monospace;
}

.card-body {
  margin-bottom: var(--spacing-4);
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-2);
  margin-bottom: var(--spacing-3);
  font-size: var(--text-sm);
}

.info-row .el-icon {
  color: var(--color-primary);
  margin-top: 2px;
  flex-shrink: 0;
}

.info-row .label {
  color: var(--text-secondary);
  flex-shrink: 0;
}

.info-row .value {
  color: var(--text-primary);
  flex: 1;
}

.info-row.complaint .value {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: var(--spacing-3);
  border-top: 1px solid var(--border-color);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-6);
}

.record-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: var(--spacing-6);
}

.detail-section h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-4);
  padding-bottom: var(--spacing-2);
  border-bottom: 2px solid var(--color-primary);
}

.detail-section:last-child {
  margin-bottom: 0;
}
</style>
