<template>
  <div class="my-prescriptions">
    <div class="page-header">
      <h1>我的处方</h1>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索处方编号或医生姓名"
        clearable
        style="width: 300px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select
        v-model="searchForm.prescriptionType"
        placeholder="处方类型"
        clearable
        style="width: 150px"
      >
        <el-option label="西药" :value="1" />
        <el-option label="中药" :value="2" />
      </el-select>
      <el-select
        v-model="searchForm.status"
        placeholder="处方状态"
        clearable
        style="width: 150px"
      >
        <el-option label="未缴费" :value="1" />
        <el-option label="已缴费" :value="2" />
        <el-option label="已取药" :value="3" />
      </el-select>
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

    <!-- 处方列表 -->
    <div v-loading="loading" class="prescriptions-container">
      <el-empty v-if="!loading && prescriptionList.length === 0" description="暂无处方记录" />

      <div v-else class="prescriptions-grid">
        <div
          v-for="prescription in prescriptionList"
          :key="prescription.id"
          class="prescription-card"
          @click="viewDetail(prescription)"
        >
          <div class="card-header">
            <div class="prescription-info">
              <h3>{{ prescription.prescriptionNo }}</h3>
              <el-tag :type="getStatusType(prescription.status)" size="small">
                {{ prescription.statusName }}
              </el-tag>
            </div>
            <div class="prescription-type">
              <el-tag :type="prescription.prescriptionType === 1 ? 'success' : 'warning'" effect="plain">
                {{ prescription.prescriptionTypeName }}
              </el-tag>
            </div>
          </div>

          <div class="card-body">
            <div class="info-row">
              <el-icon><User /></el-icon>
              <span class="label">医生：</span>
              <span class="value">{{ prescription.doctorName }}</span>
            </div>
            <div class="info-row">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="label">科室：</span>
              <span class="value">{{ prescription.departmentName }}</span>
            </div>
            <div class="info-row">
              <el-icon><Calendar /></el-icon>
              <span class="label">开具时间：</span>
              <span class="value">{{ prescription.createTime }}</span>
            </div>
            <div class="info-row amount">
              <el-icon><Money /></el-icon>
              <span class="label">总金额：</span>
              <span class="value price">¥{{ prescription.totalAmount }}</span>
            </div>
            <div v-if="prescription.remark" class="info-row remark">
              <el-icon><Document /></el-icon>
              <span class="label">备注：</span>
              <span class="value">{{ prescription.remark }}</span>
            </div>
          </div>

          <div class="card-footer">
            <el-button type="primary" link @click.stop="viewDetail(prescription)">
              <el-icon><View /></el-icon>
              查看详情
            </el-button>
            <el-button
              v-if="prescription.status === 1"
              type="success"
              link
              @click.stop="handlePayment(prescription)"
            >
              <el-icon><CreditCard /></el-icon>
              去缴费
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="prescriptionList.length > 0" class="pagination">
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

    <!-- 处方详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="处方详情"
      width="900px"
      :close-on-click-modal="false"
    >
      <div v-if="currentPrescription" class="prescription-detail">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="处方编号">
              {{ currentPrescription.prescriptionNo }}
            </el-descriptions-item>
            <el-descriptions-item label="处方类型">
              <el-tag :type="currentPrescription.prescriptionType === 1 ? 'success' : 'warning'">
                {{ currentPrescription.prescriptionTypeName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="医生姓名">
              {{ currentPrescription.doctorName }}
            </el-descriptions-item>
            <el-descriptions-item label="科室">
              {{ currentPrescription.departmentName }}
            </el-descriptions-item>
            <el-descriptions-item label="开具时间">
              {{ currentPrescription.createTime }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(currentPrescription.status)">
                {{ currentPrescription.statusName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="总金额" :span="2">
              <span class="total-amount">¥{{ currentPrescription.totalAmount }}</span>
            </el-descriptions-item>
            <el-descriptions-item v-if="currentPrescription.remark" label="备注" :span="2">
              {{ currentPrescription.remark }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h3>药品明细</h3>
          <el-table :data="currentPrescription.details" border stripe>
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="medicineName" label="药品名称" min-width="150" />
            <el-table-column prop="specification" label="规格" width="120" />
            <el-table-column prop="quantity" label="数量" width="80" align="center">
              <template #default="{ row }">
                {{ row.quantity }} {{ row.unit }}
              </template>
            </el-table-column>
            <el-table-column prop="dosage" label="用法用量" min-width="120" />
            <el-table-column prop="frequency" label="频次" width="100" />
            <el-table-column prop="duration" label="疗程" width="100" />
            <el-table-column prop="unitPrice" label="单价" width="100" align="right">
              <template #default="{ row }">
                ¥{{ row.unitPrice }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="100" align="right">
              <template #default="{ row }">
                ¥{{ row.totalPrice }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="currentPrescription && currentPrescription.status === 1"
          type="success"
          @click="handlePayment(currentPrescription)"
        >
          <el-icon><CreditCard /></el-icon>
          去缴费
        </el-button>
        <el-button type="primary" @click="printPrescription">
          <el-icon><Printer /></el-icon>
          打印
        </el-button>
      </template>
    </el-dialog>

    <!-- 支付对话框 -->
    <PaymentDialog
      v-model="paymentDialogVisible"
      :order-type="2"
      :related-id="currentPaymentPrescription?.id || 0"
      :amount="Number(currentPaymentPrescription?.totalAmount || 0)"
      :subject="`处方缴费-${currentPaymentPrescription?.prescriptionNo || ''}`"
      :body="`处方药费支付`"
      @success="handlePaymentSuccess"
    />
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
  Money,
  Document,
  View,
  CreditCard,
  Printer
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPatientPrescriptions, getPrescriptionDetail } from '@/api/prescription'
import PaymentDialog from '@/components/PaymentDialog.vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  keyword: '',
  prescriptionType: null,
  status: null,
  dateRange: []
})

// 处方列表
const loading = ref(false)
const prescriptionList = ref([])

// 分页
const pagination = reactive({
  page: 1,
  size: 6,
  total: 0
})

// 详情对话框
const detailVisible = ref(false)
const currentPrescription = ref(null)

// 加载处方列表
const loadPrescriptions = async () => {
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

    const data = await getPatientPrescriptions(patientId)
    // 后端返回的是数组，前端进行筛选和分页
    let filteredData = Array.isArray(data) ? data : []

    // 关键词筛选
    if (searchForm.keyword) {
      const keyword = searchForm.keyword.toLowerCase()
      filteredData = filteredData.filter(prescription =>
        prescription.prescriptionNo?.toLowerCase().includes(keyword) ||
        prescription.doctorName?.toLowerCase().includes(keyword)
      )
    }

    // 处方类型筛选
    if (searchForm.prescriptionType) {
      filteredData = filteredData.filter(prescription =>
        prescription.prescriptionType === searchForm.prescriptionType
      )
    }

    // 状态筛选
    if (searchForm.status !== null) {
      filteredData = filteredData.filter(prescription =>
        prescription.status === searchForm.status
      )
    }

    // 日期筛选
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      const [startDate, endDate] = searchForm.dateRange
      filteredData = filteredData.filter(prescription => {
        const createTime = new Date(prescription.createTime)
        return createTime >= new Date(startDate) && createTime <= new Date(endDate)
      })
    }

    // 前端分页
    pagination.total = filteredData.length
    const start = (pagination.page - 1) * pagination.size
    const end = start + pagination.size
    prescriptionList.value = filteredData.slice(start, end)
  } catch (error) {
    console.error('加载处方列表失败:', error)
    ElMessage.error(error.message || '加载处方列表失败')
    prescriptionList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadPrescriptions()
}

// 页码改变
const handlePageChange = () => {
  loadPrescriptions()
}

// 每页数量改变
const handleSizeChange = () => {
  pagination.page = 1
  loadPrescriptions()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.prescriptionType = null
  searchForm.status = null
  searchForm.dateRange = []
  handleSearch()
}

// 查看详情
const viewDetail = async (prescription) => {
  try {
    currentPrescription.value = await getPrescriptionDetail(prescription.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '加载处方详情失败')
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

// 支付对话框
const paymentDialogVisible = ref(false)
const currentPaymentPrescription = ref(null)

// 去缴费
const handlePayment = (prescription) => {
  console.log('点击缴费按钮，处方信息:', prescription)
  currentPaymentPrescription.value = prescription
  paymentDialogVisible.value = true
  console.log('支付对话框状态:', paymentDialogVisible.value)
}

// 支付成功回调
const handlePaymentSuccess = () => {
  console.log('支付成功回调')
  paymentDialogVisible.value = false
  detailVisible.value = false
  ElMessage.success('支付成功')
  // 延迟刷新，确保消息显示
  setTimeout(() => {
    loadPrescriptions()
  }, 500)
}

// 打印处方
const printPrescription = () => {
  ElMessage.info('打印功能开发中...')
}

// 页面加载
onMounted(() => {
  loadPrescriptions()
})
</script>

<style scoped>
.my-prescriptions {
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
  flex-wrap: wrap;
}

.prescriptions-container {
  min-height: 400px;
}

.prescriptions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: var(--spacing-5);
  margin-bottom: var(--spacing-6);
}

.prescription-card {
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  padding: var(--spacing-5);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.prescription-card:hover {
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

.prescription-info h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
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

.info-row.amount .value.price {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-danger);
}

.info-row.remark .value {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--spacing-3);
  border-top: 1px solid var(--border-color);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-6);
}

.prescription-detail {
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

.total-amount {
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  color: var(--color-danger);
}
</style>
