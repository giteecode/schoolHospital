<template>
  <div class="doctor-layout">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>校医院管理系统 - 医生端</h2>
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            class="header-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/doctor/workbench">
              <el-icon><Monitor /></el-icon>
              <span>工作台</span>
            </el-menu-item>
            <el-menu-item index="/doctor/appointments">
              <el-icon><Calendar /></el-icon>
              <span>我的预约</span>
            </el-menu-item>
            <el-menu-item index="/doctor/medical-records">
              <el-icon><Document /></el-icon>
              <span>病历管理</span>
            </el-menu-item>
            <el-menu-item index="/doctor/prescriptions">
              <el-icon><Tickets /></el-icon>
              <span>处方管理</span>
            </el-menu-item>
            <el-menu-item index="/doctor/examinations">
              <el-icon><Document /></el-icon>
              <span>检查管理</span>
            </el-menu-item>
            <el-menu-item index="/doctor/isolation-records">
              <el-icon><House /></el-icon>
              <span>住院记录</span>
            </el-menu-item>
            <el-menu-item index="/doctor/messages">
              <el-icon><ChatLineRound /></el-icon>
              <span>我的消息</span>
            </el-menu-item>
            <el-menu-item index="/doctor/ai-chat">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI助手</span>
            </el-menu-item>
            <el-menu-item index="/doctor/profile">
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </el-menu-item>
          </el-menu>
          <div class="user-info">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar || defaultAvatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName || '医生' }}</span>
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
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Monitor, User, ArrowDown, SwitchButton, Document, Tickets, Calendar, ChatDotRound, ChatLineRound, House } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const activeMenu = computed(() => route.path)

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/doctor/profile')
  } else if (command === 'logout') {
    handleLogout()
  }
}

const handleLogout = async () => {
  await userStore.logout()
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped lang="scss">
.doctor-layout {
  height: 100vh;

  .el-header {
    background: #67c23a;
    color: #fff;
    display: flex;
    align-items: center;
    padding: 0;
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

      :deep(.el-menu-item) {
        color: rgba(255, 255, 255, 0.8);
        border-bottom: 2px solid transparent;

        &:hover {
          background: rgba(255, 255, 255, 0.1);
          color: #fff;
        }

        &.is-active {
          color: #fff;
          border-bottom-color: #fff;
          background: rgba(255, 255, 255, 0.1);
        }
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-left: 20px;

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
