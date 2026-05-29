import request from '@/utils/request'

/**
 * 获取权限树（所有权限）
 */
export function getPermissionTree() {
  return request({
    url: '/api/permission/tree',
    method: 'get'
  })
}

/**
 * 获取当前用户的菜单树
 */
export function getMenuTree() {
  return request({
    url: '/api/permission/menu-tree',
    method: 'get'
  })
}

/**
 * 根据ID查询权限详情
 */
export function getPermissionById(id) {
  return request({
    url: `/api/permission/${id}`,
    method: 'get'
  })
}

/**
 * 创建权限
 */
export function createPermission(data) {
  return request({
    url: '/api/permission',
    method: 'post',
    data
  })
}

/**
 * 更新权限
 */
export function updatePermission(id, data) {
  return request({
    url: `/api/permission/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除权限
 */
export function deletePermission(id) {
  return request({
    url: `/api/permission/${id}`,
    method: 'delete'
  })
}
