import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import { getMenuTree } from '@/api/permission'
import router from '@/router'
import { transformMenuToRoutes, buildSidebarMenu, addDynamicRoutes } from '@/router/utils'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const menuTree = ref(JSON.parse(localStorage.getItem('menuTree') || '[]'))
  const sidebarMenu = ref(JSON.parse(localStorage.getItem('sidebarMenu') || '[]'))
  const routesLoaded = ref(localStorage.getItem('routesLoaded') === 'true')

  // 初始化时，如果有缓存的菜单树，恢复动态路由
  if (routesLoaded.value && menuTree.value.length > 0) {
    const routes = transformMenuToRoutes(menuTree.value)
    addDynamicRoutes(router, routes, 'Admin')
  }

  // 加载用户菜单
  const loadUserMenu = async () => {
    try {
      const data = await getMenuTree()
      menuTree.value = data

      // 构建侧边栏菜单
      sidebarMenu.value = buildSidebarMenu(data)

      // 持久化到 localStorage
      localStorage.setItem('menuTree', JSON.stringify(menuTree.value))
      localStorage.setItem('sidebarMenu', JSON.stringify(sidebarMenu.value))

      // 动态添加路由
      const routes = transformMenuToRoutes(data)
      addDynamicRoutes(router, routes, 'Admin')
      routesLoaded.value = true
      localStorage.setItem('routesLoaded', 'true')

      return data
    } catch (error) {
      console.error('加载用户菜单失败:', error)
      throw error
    }
  }

  // 登录
  const login = async (loginForm) => {
    try {
      const data = await loginApi(loginForm)
      const { token: newToken, ...info } = data

      // 保存token和用户信息
      token.value = newToken
      userInfo.value = info

      // 持久化到localStorage
      localStorage.setItem('token', newToken)
      localStorage.setItem('userInfo', JSON.stringify(info))

      // 如果是管理员，加载菜单
      if (info.userType === 3) {
        await loadUserMenu()
      }

      return data
    } catch (error) {
      throw error
    }
  }

  // 登出
  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      console.error('登出失败:', error)
    } finally {
      // 清除token和用户信息
      token.value = ''
      userInfo.value = {}
      menuTree.value = []
      sidebarMenu.value = []
      routesLoaded.value = false

      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menuTree')
      localStorage.removeItem('sidebarMenu')
      localStorage.removeItem('routesLoaded')
    }
  }

  // 更新用户信息
  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return {
    token,
    userInfo,
    menuTree,
    sidebarMenu,
    routesLoaded,
    login,
    logout,
    updateUserInfo,
    loadUserMenu
  }
})
