<template>
  <div class="doctor-schedule">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">我的排班</span>
        </div>
      </template>

      <el-table
        :data="schedules"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column label="日期" prop="scheduleDate" width="120" />
        <el-table-column label="时间段" width="100">
          <template #default="{ row }">
            {{ getTimeSlotName(row.timeSlot) }}
          </template>
        </el-table-column>
        <el-table-column label="科室" prop="departmentName" width="120" />
        <el-table-column label="总号源" prop="totalQuota" width="100" align="center" />
        <el-table-column label="可用号源" prop="availableQuota" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.availableQuota > 0 ? 'success' : 'danger'">
              {{ row.availableQuota }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停诊' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="180" />
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getSchedulePage } from '@/api/schedule'

const userStore = useUserStore()
const loading = ref(false)
const schedules = ref([])
const total = ref(0)
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  doctorId: null
})

// 获取排班列表
const fetchSchedules = async () => {
  loading.value = true
  try {
    const doctorId = userStore.userInfo?.doctorId
    if (!doctorId) {
      ElMessage.warning('未找到医生信息')
      return
    }

    queryParams.value.doctorId = doctorId
    const data = await getSchedulePage(queryParams.value)

    if (data && data.records) {
      schedules.value = data.records
      total.value = data.total || 0
    } else {
      schedules.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('获取排班列表失败:', error)
    ElMessage.error('获取排班列表失败')
  } finally {
    loading.value = false
  }
}

// 页码改变
const handlePageChange = (page) => {
  queryParams.value.pageNum = page
  fetchSchedules()
}

// 每页数量改变
const handleSizeChange = (size) => {
  queryParams.value.pageSize = size
  queryParams.value.pageNum = 1
  fetchSchedules()
}

// 获取时间段名称
const getTimeSlotName = (timeSlot) => {
  const map = {
    1: '上午',
    2: '下午',
    3: '晚上'
  }
  return map[timeSlot] || '未知'
}

onMounted(() => {
  fetchSchedules()
})
</script>

<style scoped lang="scss">
.doctor-schedule {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title {
      font-size: 18px;
      font-weight: bold;
    }
  }
}
</style>
