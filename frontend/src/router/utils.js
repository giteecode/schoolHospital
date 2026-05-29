/**
 * 路由工具函数
 * 用于动态路由生成和管理
 */

// 管理后台页面组件映射
const adminViewsMap = {
  '/admin/dashboard': () => import('@/views/admin/Dashboard.vue'),
  '/admin/departments': () => import('@/views/admin/DepartmentManage.vue'),
  '/admin/doctors': () => import('@/views/admin/DoctorManage.vue'),
  '/admin/schedules': () => import('@/views/admin/ScheduleManage.vue'),
  '/admin/appointments': () => import('@/views/admin/AppointmentManage.vue'),
  '/admin/users': () => import('@/views/admin/UserManage.vue'),
  '/admin/roles': () => import('@/views/admin/RoleManage.vue'),
  '/admin/permissions': () => import('@/views/admin/PermissionManage.vue'),
  '/admin/settings': () => import('@/views/admin/SystemSettings.vue'),
  '/admin/health-articles/management': () => import('@/views/admin/HealthArticleManagement.vue'),
  '/admin/medicines': () => import('@/views/admin/MedicineManage.vue'),
  '/admin/inventory': () => import('@/views/admin/InventoryManage.vue'),
  '/admin/inventory-alerts': () => import('@/views/admin/InventoryAlerts.vue'),
  '/admin/health-lectures': () => import('@/views/admin/HealthLectureManage.vue'),
  '/admin/isolation-wards': () => import('@/views/admin/IsolationWardManage.vue'),
  '/admin/isolation-records': () => import('@/views/admin/IsolationRecordManage.vue'),
  '/admin/examination-items': () => import('@/views/admin/ExaminationItemManage.vue'),
  '/admin/payment-orders': () => import('@/views/admin/PaymentOrders.vue'),
  '/admin/medical-records': () => import('@/views/admin/MedicalRecordManage.vue'),
  '/admin/prescriptions': () => import('@/views/admin/PrescriptionManage.vue'),
  '/admin/examinations': () => import('@/views/admin/ExaminationManage.vue'),
  '/admin/operation-log': () => import('@/views/admin/OperationLog.vue')
}

/**
 * 将后端返回的菜单树转换为前端路由配置
 * @param {Array} menuTree - 后端返回的菜单树
 * @returns {Array} 路由配置数组
 */
export function transformMenuToRoutes(menuTree) {
  const routes = []

  const traverse = (menus) => {
    menus.forEach(menu => {
      // 只处理菜单类型（permissionType === 1）且有路径的项
      if (menu.permissionType === 1 && menu.path) {
        const route = {
          path: menu.path.replace('/admin/', ''), // 移除 /admin/ 前缀，因为会作为子路由
          name: generateRouteName(menu.path),
          component: adminViewsMap[menu.path],
          meta: {
            title: menu.permissionName,
            icon: menu.icon,
            permissionCode: menu.permissionCode
          }
        }

        // 如果组件映射中没有对应的组件，使用默认的空页面
        if (!route.component) {
          console.warn(`未找到路由 ${menu.path} 对应的组件`)
          route.component = () => import('@/views/error/404.vue')
        }

        routes.push(route)
      }

      // 递归处理子菜单
      if (menu.children && menu.children.length > 0) {
        traverse(menu.children)
      }
    })
  }

  traverse(menuTree)
  return routes
}

/**
 * 根据路径生成路由名称
 * @param {String} path - 路由路径
 * @returns {String} 路由名称
 */
function generateRouteName(path) {
  // /admin/users -> AdminUsers
  // /admin/roles -> AdminRoles
  const parts = path.split('/').filter(Boolean)
  return parts
    .map(part => part.charAt(0).toUpperCase() + part.slice(1))
    .join('')
}

/**
 * 将菜单树扁平化为菜单列表（用于侧边栏显示）
 * @param {Array} menuTree - 菜单树
 * @returns {Array} 扁平化的菜单列表
 */
export function flattenMenuTree(menuTree) {
  const result = []

  const traverse = (menus, level = 0) => {
    menus.forEach(menu => {
      // 只处理菜单类型
      if (menu.permissionType === 1) {
        result.push({
          id: menu.id,
          path: menu.path,
          name: menu.permissionName,
          icon: menu.icon,
          level,
          parentId: menu.parentId,
          sort: menu.sort
        })

        // 递归处理子菜单
        if (menu.children && menu.children.length > 0) {
          traverse(menu.children, level + 1)
        }
      }
    })
  }

  traverse(menuTree)
  return result
}

/**
 * 构建侧边栏菜单树（保持树形结构）
 * @param {Array} menuTree - 后端返回的菜单树
 * @returns {Array} 侧边栏菜单树
 */
export function buildSidebarMenu(menuTree) {
  const buildMenu = (menus) => {
    return menus
      .filter(menu => menu.permissionType === 1) // 只保留菜单类型
      .map(menu => ({
        id: menu.id,
        path: menu.path,
        name: menu.permissionName,
        icon: menu.icon,
        sort: menu.sort,
        children: menu.children && menu.children.length > 0
          ? buildMenu(menu.children)
          : []
      }))
      .sort((a, b) => a.sort - b.sort) // 按排序字段排序
  }

  return buildMenu(menuTree)
}

/**
 * 检查路由是否已存在
 * @param {Object} router - Vue Router 实例
 * @param {String} name - 路由名称
 * @returns {Boolean}
 */
export function hasRoute(router, name) {
  return router.hasRoute(name)
}

/**
 * 动态添加路由
 * @param {Object} router - Vue Router 实例
 * @param {Array} routes - 路由配置数组
 * @param {String} parentName - 父路由名称
 */
export function addDynamicRoutes(router, routes, parentName = 'Admin') {
  routes.forEach(route => {
    if (!hasRoute(router, route.name)) {
      router.addRoute(parentName, route)
    }
  })
}

/**
 * 移除动态路由
 * @param {Object} router - Vue Router 实例
 * @param {Array} routeNames - 要移除的路由名称数组
 */
export function removeDynamicRoutes(router, routeNames) {
  routeNames.forEach(name => {
    if (hasRoute(router, name)) {
      router.removeRoute(name)
    }
  })
}
