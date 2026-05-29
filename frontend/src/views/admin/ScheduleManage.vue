<template>
  <div class="schedule-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>排班管理</span>
          <div class="header-actions">
            <el-select
              v-model="departmentFilter"
              placeholder="选择科室"
              clearable
              style="width: 150px; margin-right: 10px"
              @change="handleDepartmentChange"
            >
              <el-option
                v-for="dept in departments"
                :key="dept.id"
                :label="dept.deptName"
                :value="dept.id"
              />
            </el-select>
            <el-select
              v-model="doctorFilter"
              placeholder="选择医生"
              clearable
              style="width: 150px; margin-right: 10px"
              @change="handleSearch"
            >
              <el-option
                v-for="doctor in doctors"
                :key="doctor.id"
                :label="doctor.doctorName"
                :value="doctor.id"
              />
            </el-select>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 240px; margin-right: 10px"
              @change="handleSearch"
            />
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增排班
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="doctorName" label="医生姓名" width="120" />
        <el-table-column prop="departmentName" label="所属科室" width="150" />
        <el-table-column prop="scheduleDate" label="排班日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="100">
          <template #default="{ row }">
            <el-tag :type="row.timeSlot === 1 ? 'success' : 'warning'">
              {{ row.timeSlot === 1 ? '上午' : '下午' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalQuota" label="总号源" width="100" />
        <el-table-column prop="availableQuota" label="剩余号源" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.availableQuota === 0 ? '#F56C6C' : '#67C23A' }">
              {{ row.availableQuota }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" size="small" @click="handleSync(row)">同步号源</el-button>
            <el-popconfirm
              title="确定要删除这个排班吗？"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="所属科室" prop="departmentId">
          <el-select
            v-model="formData.departmentId"
            placeholder="请选择科室"
            style="width: 100%"
            @change="handleFormDepartmentChange"
          >
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="医生" prop="doctorId">
          <el-select
            v-model="formData.doctorId"
            placeholder="请选择医生"
            style="width: 100%"
          >
            <el-option
              v-for="doctor in formDoctors"
              :key="doctor.id"
              :label="`${doctor.doctorName} - ${doctor.title}`"
              :value="doctor.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期" prop="scheduleDate">
          <el-date-picker
            v-model="formData.scheduleDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            :disabled-date="disabledDate"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="timeSlot">
          <el-radio-group v-model="formData.timeSlot">
            <el-radio :label="1">上午 (08:00-12:00)</el-radio>
            <el-radio :label="2">下午 (14:00-18:00)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="总号源" prop="totalQuota">
          <el-input-number
            v-model="formData.totalQuota"
            :min="1"
            :max="100"
            :step="1"
          />
          <span style="margin-left: 10px; color: #909399">个</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="2">停诊</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getSchedulePage,
  createSchedule,
  updateSchedule,
  deleteSchedule,
  syncQuotaFromRedis
} from '@/api/schedule'
import { getAllActiveDepartments } from '@/api/department'
import { getDoctorsByDepartment, getDoctorById } from '@/api/doctor'

const route = useRoute()

const loading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const departmentFilter = ref(null)
const doctorFilter = ref(null)
const dateRange = ref([])
const departments = ref([])
const doctors = ref([])
const formDoctors = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增排班')
const submitLoading = ref(false)
const formRef = ref(null)
const editId = ref(null)

const formData = reactive({
  departmentId: null,
  doctorId: null,
  scheduleDate: '',
  timeSlot: 1,
  totalQuota: 20,
  status: 1
})

const formRules = {
  departmentId: [
    { required: true, message: '请选择所属科室', trigger: 'change' }
  ],
  doctorId: [
    { required: true, message: '请选择医生', trigger: 'change' }
  ],
  scheduleDate: [
    { required: true, message: '请选择排班日期', trigger: 'change' }
  ],
  timeSlot: [
    { required: true, message: '请选择时间段', trigger: 'change' }
  ],
  totalQuota: [
    { required: true, message: '请输入总号源', trigger: 'blur' }
  ]
}

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

// 加载科室列表
const loadDepartments = async () => {
  try {
    const data = await getAllActiveDepartments()
    departments.value = data
  } catch (error) {
    ElMessage.error('加载科室列表失败')
  }
}

// 加载医生列表（根据科室）
const loadDoctorsByDepartment = async (departmentId) => {
  if (!departmentId) {
    doctors.value = []
    return
  }
  try {
    const data = await getDoctorsByDepartment(departmentId)
    doctors.value = data
  } catch (error) {
    ElMessage.error('加载医生列表失败')
  }
}

// 科室筛选变化
const handleDepartmentChange = (departmentId) => {
  doctorFilter.value = null
  loadDoctorsByDepartment(departmentId)
  handleSearch()
}

// 表单中科室变化
const handleFormDepartmentChange = async (departmentId) => {
  formData.doctorId = null
  if (!departmentId) {
    formDoctors.value = []
    return
  }
  try {
    const data = await getDoctorsByDepartment(departmentId)
    formDoctors.value = data
  } catch (error) {
    ElMessage.error('加载医生列表失败')
  }
}

// 加载排班列表
const loadSchedules = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      doctorId: doctorFilter.value
    }

    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const data = await getSchedulePage(params)
    tableData.value = data.records
    total.value = data.total
  } catch (error) {
    ElMessage.error(error.message || '加载排班列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadSchedules()
}

// 页码改变
const handlePageChange = () => {
  loadSchedules()
}

// 每页数量改变
const handleSizeChange = () => {
  pageNum.value = 1
  loadSchedules()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增排班'
  editId.value = null
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑排班'
  editId.value = row.id

  // 先加载该科室的医生列表
  await handleFormDepartmentChange(row.departmentId)

  Object.assign(formData, {
    departmentId: row.departmentId,
    doctorId: row.doctorId,
    scheduleDate: row.scheduleDate,
    timeSlot: row.timeSlot,
    totalQuota: row.totalQuota,
    status: row.status
  })
  dialogVisible.value = true
}

// 同步号源
const handleSync = async (row) => {
  try {
    await syncQuotaFromRedis(row.id)
    ElMessage.success('同步成功')
    loadSchedules()
  } catch (error) {
    ElMessage.error(error.message || '同步失败')
  }
}

// 删除
const handleDelete = async (id) => {
  try {
    await deleteSchedule(id)
    ElMessage.success('删除成功')
    loadSchedules()
  } catch (error) {
    ElMessage.error(error.message || '删除失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (editId.value) {
        await updateSchedule(editId.value, formData)
        ElMessage.success('更新成功')
      } else {
        await createSchedule(formData)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadSchedules()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    departmentId: null,
    doctorId: null,
    scheduleDate: '',
    timeSlot: 1,
    totalQuota: 20,
    status: 1
  })
  formDoctors.value = []
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    1: '正常',
    2: '停诊',
    3: '已过期'
  }
  return textMap[status] || '未知'
}

onMounted(async () => {
  await loadDepartments()

  // 如果URL中有doctorId参数，先获取医生信息，然后加载对应科室的医生列表
  const doctorIdFromQuery = route.query.doctorId
  if (doctorIdFromQuery) {
    try {
      const doctorId = parseInt(doctorIdFromQuery)
      // 获取医生详情
      const doctorInfo = await getDoctorById(doctorId)

      // 设置科室筛选
      departmentFilter.value = doctorInfo.departmentId

      // 加载该科室的医生列表
      await loadDoctorsByDepartment(doctorInfo.departmentId)

      // 设置医生筛选
      doctorFilter.value = doctorId
    } catch (error) {
      console.error('加载医生信息失败:', error)
      ElMessage.error('加载医生信息失败')
    }
  }

  loadSchedules()
})
</script>

<style scoped lang="scss">
.schedule-manage {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      align-items: center;
    }
  }
}
</style>
