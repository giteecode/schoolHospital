<template>
  <div class="notification-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">消息通知</span>
          <el-button type="primary" size="small" @click="handleMarkAllRead" :disabled="unreadCount === 0">
            <el-icon><Check /></el-icon>
            一键已读
          </el-button>
        </div>
      </template>

      <div class="notification-stats">
        <el-tag type="info">全部 {{ total }}</el-tag>
        <el-tag type="warning">未读 {{ unreadCount }}</el-tag>
      </div>

      <el-table
        :data="notifications"
        style="width: 100%"
        v-loading="loading"
        @row-click="handleRowClick"
        :row-class-name="getRowClassName"
      >
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-badge :is-dot="row.isRead === 0" type="danger">
              <el-icon :size="20" :color="getTypeColor(row.type)">
                <component :is="getTypeIcon(row.type)" />
              </el-icon>
            </el-badge>
          </template>
        </el-table-column>

        <el-table-column label="标题" prop="title" min-width="150">
          <template #default="{ row }">
            <span :class="{ 'unread-title': row.isRead === 0 }">{{ row.title }}</span>
          </template>
        </el-table-column>

        <el-table-column label="内容" prop="content" min-width="250" show-overflow-tooltip />

        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.isRead === 0"
              type="primary"
              size="small"
              link
              @click.stop="handleMarkRead(row.id)"
            >
              标记已读
            </el-button>
            <el-tag v-else type="success" size="small">已读</el-tag>
          </template>
        </el-table-column>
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Bell, SuccessFilled, WarningFilled, InfoFilled } from '@element-plus/icons-vue'
import { getMyNotifications, markAsRead, markAllAsRead } from '@/api/notification'

const loading = ref(false)
const notifications = ref([])
const total = ref(0)
const queryParams = ref({
  pageNum: 1,
  pageSize: 10
})

const unreadCount = computed(() => {
  return notifications.value.filter(n => n.isRead === 0).length
})

// 获取通知列表
const fetchNotifications = async () => {
  loading.value = true
  try {
    const data = await getMyNotifications(queryParams.value)
    console.log('通知列表API返回:', data)

    // 新的分页格式：data 是 Page 对象，包含 records 和 total
    if (data && data.records) {
      notifications.value = data.records
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      // 兼容旧格式：直接是数组
      notifications.value = data
      total.value = data.length
    } else {
      notifications.value = []
      total.value = 0
    }

    console.log('处理后的通知列表:', notifications.value)
  } catch (error) {
    console.error('获取通知列表失败:', error)
    ElMessage.error('获取通知列表失败')
  } finally {
    loading.value = false
  }
}

// 标记单条为已读
const handleMarkRead = async (id) => {
  try {
    await markAsRead(id)
    ElMessage.success('已标记为已读')
    fetchNotifications()
  } catch (error) {
    console.error('标记已读失败:', error)
    ElMessage.error('标记已读失败')
  }
}

// 一键已读
const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有未读消息标记为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await markAllAsRead()
    ElMessage.success('已全部标记为已读')
    fetchNotifications()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('一键已读失败:', error)
      ElMessage.error('一键已读失败')
    }
  }
}

// 点击行标记为已读
const handleRowClick = (row) => {
  if (row.isRead === 0) {
    handleMarkRead(row.id)
  }
}

// 页码改变
const handlePageChange = (page) => {
  queryParams.value.pageNum = page
  fetchNotifications()
}

// 每页数量改变
const handleSizeChange = (size) => {
  queryParams.value.pageSize = size
  queryParams.value.pageNum = 1
  fetchNotifications()
}

// 获取行样式
const getRowClassName = ({ row }) => {
  return row.isRead === 0 ? 'unread-row' : ''
}

// 获取通知类型图标
const getTypeIcon = (type) => {
  const iconMap = {
    1: 'SuccessFilled', // 预约成功
    2: 'WarningFilled', // 预约取消
    3: 'InfoFilled',    // 就诊提醒
    4: 'Bell'           // 系统公告
  }
  return iconMap[type] || 'Bell'
}

// 获取通知类型颜色
const getTypeColor = (type) => {
  const colorMap = {
    1: '#67c23a', // 预约成功 - 绿色
    2: '#e6a23c', // 预约取消 - 橙色
    3: '#409eff', // 就诊提醒 - 蓝色
    4: '#909399'  // 系统公告 - 灰色
  }
  return colorMap[type] || '#909399'
}

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '-'

  const date = new Date(timeStr)
  const now = new Date()
  const diff = Math.floor((now - date) / 1000)

  // 1分钟内
  if (diff < 60) return '刚刚'
  // 1小时内
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  // 24小时内
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  // 7天内
  if (diff < 604800) return `${Math.floor(diff / 86400)}天前`

  // 超过7天，显示完整日期
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  // 如果是今年，不显示年份
  if (year === now.getFullYear()) {
    return `${month}-${day} ${hours}:${minutes}`
  }

  return `${year}-${month}-${day} ${hours}:${minutes}`
}

onMounted(() => {
  fetchNotifications()
})
</script>

<style scoped lang="scss">
.notification-list {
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

  .notification-stats {
    margin-bottom: 20px;
    display: flex;
    gap: 10px;
  }

  :deep(.unread-row) {
    background-color: #f0f9ff;
    cursor: pointer;

    &:hover {
      background-color: #e6f4ff;
    }
  }

  .unread-title {
    font-weight: bold;
    color: #303133;
  }

  :deep(.el-table__row) {
    cursor: pointer;
  }
}
</style>
