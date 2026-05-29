<template>
  <div class="admin-layout">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>校医院管理系统 - 管理端</h2>
          <div class="user-info">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar || defaultAvatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName || '系统管理员' }}</span>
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
      <el-container>
        <el-aside width="200px">
          <el-menu
            :default-active="activeMenu"
            class="admin-menu"
            @select="handleMenuSelect"
          >
            <template v-for="menu in sidebarMenu" :key="menu.id">
              <!-- 有子菜单的情况 -->
              <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="String(menu.id)">
                <template #title>
                  <el-icon v-if="menu.icon">
                    <component :is="getIconComponent(menu.icon)" />
                  </el-icon>
                  <span>{{ menu.name }}</span>
                </template>
                <el-menu-item
                  v-for="child in menu.children"
                  :key="child.id"
                  :index="child.path"
                >
                  <el-icon v-if="child.icon">
                    <component :is="getIconComponent(child.icon)" />
                  </el-icon>
                  <span>{{ child.name }}</span>
                </el-menu-item>
              </el-sub-menu>

              <!-- 无子菜单的情况 -->
              <el-menu-item v-else :index="menu.path">
                <el-icon v-if="menu.icon">
                  <component :is="getIconComponent(menu.icon)" />
                </el-icon>
                <span>{{ menu.name }}</span>
              </el-menu-item>
            </template>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, ArrowDown, SwitchButton } from '@element-plus/icons-vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const activeMenu = computed(() => route.path)

// 默认菜单（当后端菜单未加载时使用）
const defaultMenu = [
  {
    id: 1,
    path: '/admin/dashboard',
    name: '仪表盘',
    icon: 'DataAnalysis',
    sort: 1,
    children: []
  },
  {
    id: 2,
    path: '/admin/departments',
    name: '科室管理',
    icon: 'OfficeBuilding',
    sort: 2,
    children: []
  },
  {
    id: 3,
    path: '/admin/doctors',
    name: '医生管理',
    icon: 'User',
    sort: 3,
    children: []
  },
  {
    id: 4,
    path: '/admin/appointments',
    name: '预约管理',
    icon: 'Calendar',
    sort: 4,
    children: []
  },
  {
    id: 5,
    path: '/admin/users',
    name: '用户管理',
    icon: 'UserFilled',
    sort: 5,
    children: []
  },
  {
    id: 6,
    path: '/admin/settings',
    name: '系统设置',
    icon: 'Setting',
    sort: 6,
    children: []
  },
  {
    id: 7,
    path: '/admin/operation-log',
    name: '操作日志',
    icon: 'Document',
    sort: 7,
    children: []
  }
]

const sidebarMenu = computed(() => {
  // 如果后端菜单为空，使用默认菜单
  return userStore.sidebarMenu && userStore.sidebarMenu.length > 0
    ? userStore.sidebarMenu
    : defaultMenu
})

// 获取图标组件
const getIconComponent = (iconName) => {
  return ElementPlusIconsVue[iconName] || ElementPlusIconsVue.Menu
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/admin/profile')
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
.admin-layout {
  height: 100vh;

  .el-header {
    background: #409eff;
    color: #fff;
    display: flex;
    align-items: center;
    padding: 0;
  }

  .header-content {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      white-space: nowrap;
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;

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

  .el-aside {
    background: #fff;
    border-right: 1px solid #e6e6e6;
  }

  .admin-menu {
    border-right: none;
    height: 100%;
  }

  .el-main {
    background: #f5f7fa;
  }
}
</style>
