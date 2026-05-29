<template>
  <div class="patient-layout">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>校医院管理系统</h2>
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            class="header-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/patient/home">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/patient/departments">
              <el-icon><OfficeBuilding /></el-icon>
              <span>预约挂号</span>
            </el-menu-item>
            <el-sub-menu index="medical-records">
              <template #title>
                <el-icon><Folder /></el-icon>
                <span>就医记录</span>
              </template>
              <el-menu-item index="/patient/my-appointments">
                <el-icon><Calendar /></el-icon>
                <span>我的预约</span>
              </el-menu-item>
              <el-menu-item index="/patient/my-medical-records">
                <el-icon><Document /></el-icon>
                <span>我的病历</span>
              </el-menu-item>
              <el-menu-item index="/patient/my-prescriptions">
                <el-icon><Tickets /></el-icon>
                <span>我的处方</span>
              </el-menu-item>
              <el-menu-item index="/patient/my-examinations">
                <el-icon><DocumentChecked /></el-icon>
                <span>我的检查</span>
              </el-menu-item>
              <el-menu-item index="/patient/my-isolation-history">
                <el-icon><House /></el-icon>
                <span>住院历史</span>
              </el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="health">
              <template #title>
                <el-icon><Reading /></el-icon>
                <span>健康讲座</span>
              </template>
              <el-menu-item index="/patient/lectures">
                <el-icon><Calendar /></el-icon>
                <span>讲座列表</span>
              </el-menu-item>
              <el-menu-item index="/patient/my-lectures">
                <el-icon><Tickets /></el-icon>
                <span>我的讲座</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/patient/messages">
              <el-icon><ChatLineRound /></el-icon>
              <span>我的消息</span>
            </el-menu-item>
            <el-menu-item index="/patient/ai-chat">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI助手</span>
            </el-menu-item>
            <el-menu-item index="/patient/profile">
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </el-menu-item>
          </el-menu>
          <div class="user-info">
            <!-- 通知铃铛 -->
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
              <el-icon class="notification-icon" @click="goToNotifications" :size="20">
                <Bell />
              </el-icon>
            </el-badge>

            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar || defaultAvatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName || '患者' }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Document, HomeFilled, User, ArrowDown, SwitchButton, Bell, Calendar, Tickets, DocumentChecked, ChatDotRound, ChatLineRound, Reading, House, Folder } from '@element-plus/icons-vue'
import { getUnreadCount } from '@/api/notification'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const unreadCount = ref(0)

const activeMenu = computed(() => {
  // 首页
  if (route.path === '/patient/home' || route.path === '/patient') {
    return '/patient/home'
  }
  // 如果在预约相关页面，高亮"预约挂号"菜单
  if (route.path.includes('/patient/departments') ||
      route.path.includes('/patient/doctors') ||
      route.path.includes('/patient/appointment')) {
    return '/patient/departments'
  }
  // 如果在就医记录相关页面，返回具体路径
  if (route.path.includes('/patient/my-appointments') ||
      route.path.includes('/patient/my-medical-records') ||
      route.path.includes('/patient/my-prescriptions') ||
      route.path.includes('/patient/my-examinations') ||
      route.path.includes('/patient/my-isolation-history')) {
    return route.path
  }
  // 如果在健康讲座相关页面，返回具体路径
  if (route.path.includes('/patient/lectures') ||
      route.path.includes('/patient/my-lectures')) {
    return route.path
  }
  return route.path
})

// 获取未读通知数量
const fetchUnreadCount = async () => {
  try {
    const data = await getUnreadCount()
    unreadCount.value = data || 0
  } catch (error) {
    console.error('获取未读通知数量失败:', error)
  }
}

// 跳转到通知列表页面
const goToNotifications = () => {
  fetchUnreadCount() // 点击时刷新未读数量
  router.push('/patient/notifications')
}

const handleMenuSelect = (index) => {
  console.log('Menu selected:', index)
  router.push(index)
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/patient/profile')
  } else if (command === 'logout') {
    handleLogout()
  }
}

const handleLogout = async () => {
  try {
    await userStore.logout()
    ElMessage.success('退出成功')
    router.push('/login')
  } catch (error) {
    console.error('Logout error:', error)
    ElMessage.error('退出失败')
  }
}

onMounted(() => {
  fetchUnreadCount() // 初始加载时获取一次
})
</script>

<style scoped lang="scss">
.patient-layout {
  height: 100vh;

  .el-header {
    background: #409eff;
    color: #fff;
    display: flex;
    align-items: center;
    padding: 0;
    z-index: 1000;
  }

  .header-content {
    width: 100%;
    display: flex;
    align-items: center;
    padding: 0 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      margin-right: 40px;
      white-space: nowrap;
    }

    .header-menu {
      flex: 1;
      background: transparent;
      border: none;

      :deep(.el-menu-item),
      :deep(.el-sub-menu__title) {
        color: rgba(255, 255, 255, 0.8);
        border-bottom: 2px solid transparent;
        cursor: pointer;
        pointer-events: auto;

        &:hover {
          background: rgba(255, 255, 255, 0.1) !important;
          color: #fff !important;
        }

        &.is-active {
          color: #fff !important;
          border-bottom-color: #fff !important;
          background: rgba(255, 255, 255, 0.15) !important;
          font-weight: 600;
        }
      }

      :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
        color: #fff !important;
        border-bottom-color: #fff !important;
        background: rgba(255, 255, 255, 0.15) !important;
        font-weight: 600;
      }

      :deep(.el-sub-menu) {
        .el-icon {
          color: inherit;
        }
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-left: 20px;

      .notification-badge {
        cursor: pointer;

        .notification-icon {
          color: #fff;
          transition: all 0.3s;

          &:hover {
            transform: scale(1.1);
            color: #ffd04b;
          }
        }

        :deep(.el-badge__content) {
          background-color: #f56c6c;
          border: 2px solid #409eff;
        }
      }

      .user-dropdown {
        display: flex;
        align-items: center;
        gap: 8px;
        cursor: pointer;
        padding: 5px 10px;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background: rgba(255, 255, 255, 0.1);
        }

        .username {
          font-size: 14px;
        }
      }
    }
  }

  .el-main {
    background: #f5f7fa;
  }
}
</style>
