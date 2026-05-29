<template>
  <div class="prescriptions">
    <div class="page-header">
      <h1>处方管理</h1>
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        开具处方
      </el-button>
    </div>

    <!-- 搜索筛选 -->
    <el-form :inline="true" :model="searchForm" class="search-bar">
      <el-form-item>
        <el-input
          v-model="searchForm.patientName"
          placeholder="患者姓名"
          clearable
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item>
        <el-select
          v-model="searchForm.prescriptionType"
          placeholder="处方类型"
          clearable
          style="width: 150px"
        >
          <el-option label="西药" :value="1" />
          <el-option label="中药" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-date-picker
          v-model="searchForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 处方列表 -->
    <el-table
      v-loading="loading"
      :data="prescriptionList"
      stripe
      style="width: 100%"
    >
      <el-table-column prop="prescriptionNo" label="处方编号" width="150" />
      <el-table-column prop="patientName" label="患者姓名" width="120" />
      <el-table-column prop="prescriptionTypeName" label="处方类型" width="100" />
      <el-table-column prop="totalAmount" label="总金额" width="120">
        <template #default="{ row }">
          ¥{{ row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ row.statusName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column prop="createTime" label="开具时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="viewPrescription(row)">
            查看
          </el-button>
          <el-button
            v-if="row.status === 1"
            link
            type="primary"
            @click="editPrescription(row)"
          >
            编辑
          </el-button>
          <el-button
            v-if="row.status === 1"
            link
            type="danger"
            @click="deletePrescription(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 创建/编辑处方对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="900px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="prescriptionForm"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select
                v-model="prescriptionForm.patientId"
                placeholder="请选择患者"
                filterable
                style="width: 100%"
                @change="handlePatientChange"
              >
                <el-option
                  v-for="patient in patientList"
                  :key="patient.id"
                  :label="`${patient.realName} (${patient.username})`"
                  :value="patient.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="病历" prop="medicalRecordId">
              <el-select
                v-model="prescriptionForm.medicalRecordId"
                placeholder="请选择病历"
                filterable
                style="width: 100%"
                @change="handleMedicalRecordChange"
              >
                <el-option
                  v-for="record in medicalRecordList"
                  :key="record.id"
                  :label="`${record.recordNo} - ${record.diagnosis}`"
                  :value="record.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="处方类型" prop="prescriptionType">
              <el-radio-group v-model="prescriptionForm.prescriptionType">
                <el-radio :label="1">西药</el-radio>
                <el-radio :label="2">中药</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input
            v-model="prescriptionForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>

        <el-divider content-position="left">药品明细</el-divider>

        <el-button
          type="primary"
          size="small"
          @click="addMedicine"
          style="margin-bottom: 16px"
        >
          <el-icon><Plus /></el-icon>
          添加药品
        </el-button>

        <el-table :data="prescriptionForm.medicines" border style="width: 100%">
          <el-table-column label="药品名称" width="200">
            <template #default="{ row, $index }">
              <el-select
                v-model="row.medicineId"
                placeholder="选择药品"
                filterable
                @change="handleMedicineChange(row, $index)"
              >
                <el-option
                  v-for="medicine in medicineList"
                  :key="medicine.id"
                  :label="`${medicine.medicineName} (库存:${medicine.stock})`"
                  :value="medicine.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100">
            <template #default="{ row, $index }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="999"
                @change="calculateTotal(row, $index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="用法用量" width="150">
            <template #default="{ row }">
              <el-input v-model="row.dosage" placeholder="如: 1片" />
            </template>
          </el-table-column>
          <el-table-column label="频次" width="120">
            <template #default="{ row }">
              <el-input v-model="row.frequency" placeholder="如: 每日3次" />
            </template>
          </el-table-column>
          <el-table-column label="疗程" width="100">
            <template #default="{ row }">
              <el-input v-model="row.duration" placeholder="如: 3天" />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">
              ¥{{ row.unitPrice }}
            </template>
          </el-table-column>
          <el-table-column label="小计" width="100">
            <template #default="{ row }">
              ¥{{ row.totalPrice }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ $index }">
              <el-button
                link
                type="danger"
                @click="removeMedicine($index)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="total-amount">
          <span>总金额：</span>
          <span class="amount">¥{{ totalAmount }}</span>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看处方对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="处方详情"
      width="900px"
    >
      <div v-if="currentPrescription" class="prescription-detail">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="处方编号">{{ currentPrescription.prescriptionNo }}</el-descriptions-item>
            <el-descriptions-item label="患者姓名">{{ currentPrescription.patientName }}</el-descriptions-item>
            <el-descriptions-item label="医生姓名">{{ currentPrescription.doctorName }}</el-descriptions-item>
            <el-descriptions-item label="科室">{{ currentPrescription.departmentName }}</el-descriptions-item>
            <el-descriptions-item label="处方类型">{{ currentPrescription.prescriptionTypeName }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(currentPrescription.status)">
                {{ currentPrescription.statusName }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="总金额">¥{{ currentPrescription.totalAmount }}</el-descriptions-item>
            <el-descriptions-item label="开具时间">{{ currentPrescription.createTime }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ currentPrescription.remark || '无' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h3>药品明细</h3>
          <el-table :data="currentPrescription.details" border>
            <el-table-column prop="medicineName" label="药品名称" width="200" />
            <el-table-column prop="specification" label="规格" width="150" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="dosage" label="用法用量" width="120" />
            <el-table-column prop="frequency" label="频次" width="120" />
            <el-table-column prop="duration" label="疗程" width="100" />
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="{ row }">
                ¥{{ row.unitPrice }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="100">
              <template #default="{ row }">
                ¥{{ row.totalPrice }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useRoute } from 'vue-router'
import {
  getDoctorPrescriptions,
  createPrescription,
  updatePrescription,
  deletePrescription as deletePrescriptionApi,
  getPrescriptionDetail,
  getAvailableMedicines
} from '@/api/prescription'
import { getDoctorMedicalRecords, getPatientMedicalRecords } from '@/api/medicalRecord'
import { getUserPage } from '@/api/user'

const userStore = useUserStore()
const route = useRoute()

// 搜索表单
const searchForm = reactive({
  patientName: '',
  prescriptionType: null,
  dateRange: []
})

// 处方列表
const loading = ref(false)
const prescriptionList = ref([])

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('开具处方')
const formRef = ref(null)

// 处方表单
const prescriptionForm = reactive({
  id: null,
  medicalRecordId: null,
  patientId: null,
  doctorId: null,
  prescriptionType: 1,
  remark: '',
  medicines: []
})

// 表单验证规则
const formRules = {
  medicalRecordId: [{ required: true, message: '请选择病历', trigger: 'change' }],
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  prescriptionType: [{ required: true, message: '请选择处方类型', trigger: 'change' }]
}

// 患者列表
const patientList = ref([])

// 病历列表
const medicalRecordList = ref([])

// 药品列表
const medicineList = ref([])

// 查看处方
const viewDialogVisible = ref(false)
const currentPrescription = ref(null)

// 计算总金额
const totalAmount = computed(() => {
  const sum = prescriptionForm.medicines.reduce((total, item) => {
    return total + (parseFloat(item.totalPrice) || 0)
  }, 0)
  return sum.toFixed(2)
})

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

// 加载处方列表
const loadPrescriptions = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.page,
      pageSize: pagination.size,
      patientName: searchForm.patientName || undefined,
      prescriptionType: searchForm.prescriptionType || undefined,
      startDate: searchForm.dateRange?.[0] || undefined,
      endDate: searchForm.dateRange?.[1] || undefined
    }

    const data = await getDoctorPrescriptions(params)
    prescriptionList.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '加载处方列表失败')
  } finally {
    loading.value = false
  }
}

// 加载患者列表
const loadPatients = async () => {
  try {
    const data = await getUserPage({ userType: 1, pageSize: 1000 })
    patientList.value = data.records || data.list || []
  } catch (error) {
    console.error('加载患者列表失败:', error)
    patientList.value = []
  }
}

// 加载病历列表
const loadMedicalRecords = async (patientId = null) => {
  try {
    if (patientId) {
      // 根据患者ID查询病历
      const data = await getPatientMedicalRecords(patientId)
      medicalRecordList.value = data || []
    } else {
      // 查询所有病历
      const data = await getDoctorMedicalRecords({ pageNum: 1, pageSize: 100 })
      medicalRecordList.value = data.records || []
    }
  } catch (error) {
    console.error('加载病历列表失败:', error)
    medicalRecordList.value = []
  }
}

// 加载药品列表
const loadMedicines = async () => {
  try {
    const data = await getAvailableMedicines('')
    medicineList.value = data || []
  } catch (error) {
    console.error('加载药品列表失败:', error)
  }
}

// 患者选择变化
const handlePatientChange = (patientId) => {
  // 清空病历和药品选择
  prescriptionForm.medicalRecordId = null
  prescriptionForm.medicines = []
  // 加载该患者的病历列表
  if (patientId) {
    loadMedicalRecords(patientId)
  } else {
    medicalRecordList.value = []
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadPrescriptions()
}

// 重置
const handleReset = () => {
  searchForm.patientName = ''
  searchForm.prescriptionType = null
  searchForm.dateRange = []
  handleSearch()
}

// 页码改变
const handlePageChange = (page) => {
  pagination.page = page
  loadPrescriptions()
}

// 每页数量改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  loadPrescriptions()
}

// 显示创建对话框
const showCreateDialog = () => {
  dialogTitle.value = '开具处方'
  resetForm()

  // 如果从病历页面跳转过来，自动填充病历ID
  if (route.query.medicalRecordId) {
    prescriptionForm.medicalRecordId = Number(route.query.medicalRecordId)
    handleMedicalRecordChange(prescriptionForm.medicalRecordId)
  }

  dialogVisible.value = true
}

// 病历变更
const handleMedicalRecordChange = (medicalRecordId) => {
  const record = medicalRecordList.value.find(r => r.id === medicalRecordId)
  if (record) {
    prescriptionForm.patientId = record.patientId
  }
}

// 添加药品
const addMedicine = () => {
  prescriptionForm.medicines.push({
    medicineId: null,
    medicineName: '',
    quantity: 1,
    dosage: '',
    frequency: '',
    duration: '',
    unitPrice: 0,
    totalPrice: 0
  })
}

// 删除药品
const removeMedicine = (index) => {
  prescriptionForm.medicines.splice(index, 1)
}

// 药品变更
const handleMedicineChange = (row, index) => {
  const medicine = medicineList.value.find(m => m.id === row.medicineId)
  if (medicine) {
    row.medicineName = medicine.medicineName
    row.unitPrice = medicine.price
    calculateTotal(row, index)
  }
}

// 计算小计
const calculateTotal = (row, index) => {
  row.totalPrice = (row.quantity * row.unitPrice).toFixed(2)
}

// 编辑处方
const editPrescription = async (prescription) => {
  try {
    const detail = await getPrescriptionDetail(prescription.id)
    dialogTitle.value = '编辑处方'

    Object.assign(prescriptionForm, {
      id: detail.id,
      medicalRecordId: detail.medicalRecordId,
      patientId: detail.patientId,
      doctorId: detail.doctorId,
      prescriptionType: detail.prescriptionType,
      remark: detail.remark,
      medicines: detail.details.map(d => ({
        medicineId: d.medicineId,
        medicineName: d.medicineName,
        quantity: d.quantity,
        dosage: d.dosage,
        frequency: d.frequency,
        duration: d.duration,
        unitPrice: d.unitPrice,
        totalPrice: d.totalPrice
      }))
    })

    dialogVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '加载处方详情失败')
  }
}

// 查看处方
const viewPrescription = async (prescription) => {
  try {
    currentPrescription.value = await getPrescriptionDetail(prescription.id)
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error(error.message || '加载处方详情失败')
  }
}

// 删除处方
const deletePrescription = async (prescription) => {
  try {
    await ElMessageBox.confirm('确认删除该处方吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deletePrescriptionApi(prescription.id)
    ElMessage.success('删除成功')
    loadPrescriptions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 保存处方
const handleSave = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (prescriptionForm.medicines.length === 0) {
      ElMessage.warning('请至少添加一个药品')
      return
    }

    // 验证药品信息完整性
    for (const medicine of prescriptionForm.medicines) {
      if (!medicine.medicineId) {
        ElMessage.warning('请选择药品')
        return
      }
      if (!medicine.dosage || !medicine.frequency || !medicine.duration) {
        ElMessage.warning('请填写完整的用法用量信息')
        return
      }
    }

    try {
      // 获取医生ID
      const doctorId = userStore.userInfo?.doctorId || 1

      const data = {
        ...prescriptionForm,
        doctorId
      }

      if (prescriptionForm.id) {
        await updatePrescription(prescriptionForm.id, data)
        ElMessage.success('更新成功')
      } else {
        await createPrescription(data)
        ElMessage.success('创建成功')
      }

      dialogVisible.value = false
      loadPrescriptions()
    } catch (error) {
      ElMessage.error(error.message || '保存失败')
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(prescriptionForm, {
    id: null,
    medicalRecordId: null,
    patientId: null,
    doctorId: null,
    prescriptionType: 1,
    remark: '',
    medicines: []
  })
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 页面加载
onMounted(() => {
  loadPrescriptions()
  loadPatients()
  loadMedicalRecords()
  loadMedicines()
})
</script>

<style scoped>
.prescriptions {
  padding: var(--spacing-6);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-6);
}

.page-header h1 {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--text-primary);
}

.search-bar {
  margin-bottom: var(--spacing-4);
}

.search-bar :deep(.el-date-editor) {
  width: 240px !important;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--spacing-4);
}

.total-amount {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: var(--spacing-4);
  padding: var(--spacing-4);
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  font-size: var(--text-lg);
}

.total-amount .amount {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--primary-600);
  margin-left: var(--spacing-2);
}

.prescription-detail {
  max-height: 600px;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: var(--spacing-6);
}

.detail-section h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-3);
}
</style>
