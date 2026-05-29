import request from '@/utils/request'

/**
 * 分页查询角色列表
 */
export function getRolePage(params) {
  return request({
    url: '/api/role/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询角色详情
 */
export function getRoleById(id) {
  return request({
    url: `/api/role/${id}`,
    method: 'get'
  })
}

/**
 * 创建角色
 */
export function createRole(data) {
  return request({
    url: '/api/role',
    method: 'post',
    data
  })
}

/**
 * 更新角色
 */
export function updateRole(id, data) {
  return request({
    url: `/api/role/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除角色
 */
export function deleteRole(id) {
  return request({
    url: `/api/role/${id}`,
    method: 'delete'
  })
}

/**
 * 切换角色状态
 */
export function toggleRoleStatus(id, status) {
  return request({
    url: `/api/role/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 为角色分配权限
 */
export function assignPermissions(id, permissionIds) {
  return request({
    url: `/api/role/${id}/permissions`,
    method: 'put',
    data: { permissionIds }
  })
}

/**
 * 获取角色的权限ID列表
 */
export function getRolePermissions(id) {
  return request({
    url: `/api/role/${id}/permissions`,
    method: 'get'
  })
}
