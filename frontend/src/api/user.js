import request from '@/utils/request'

/**
 * 分页查询用户列表
 */
export function getUserPage(params) {
  return request({
    url: '/api/user/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询用户
 */
export function getUserById(id) {
  return request({
    url: `/api/user/${id}`,
    method: 'get'
  })
}

/**
 * 创建用户
 */
export function createUser(data) {
  return request({
    url: '/api/user',
    method: 'post',
    data
  })
}

/**
 * 更新用户信息
 */
export function updateUser(id, data) {
  return request({
    url: `/api/user/${id}`,
    method: 'put',
    data
  })
}

/**
 * 启用/禁用用户
 */
export function toggleUserStatus(id, status) {
  return request({
    url: `/api/user/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 重置用户密码
 */
export function resetPassword(id) {
  return request({
    url: `/api/user/${id}/reset-password`,
    method: 'put'
  })
}

/**
 * 为用户分配角色
 */
export function assignRoles(id, roleIds) {
  return request({
    url: `/api/user/${id}/roles`,
    method: 'put',
    data: roleIds
  })
}

/**
 * 获取用户的角色ID列表
 */
export function getUserRoles(id) {
  return request({
    url: `/api/user/${id}/roles`,
    method: 'get'
  })
}

/**
 * 获取当前用户个人信息
 */
export function getProfile() {
  return request({
    url: '/api/user/profile',
    method: 'get'
  })
}

/**
 * 更新当前用户个人信息
 */
export function updateProfile(data) {
  return request({
    url: '/api/user/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 */
export function changePassword(data) {
  return request({
    url: '/api/user/change-password',
    method: 'post',
    data
  })
}

/**
 * 删除用户
 */
export function deleteUser(id) {
  return request({
    url: `/api/user/${id}`,
    method: 'delete'
  })
}

/**
 * 获取用户列表（不分页）
 */
export function getUserList(params) {
  return request({
    url: '/api/user/list',
    method: 'get',
    params
  })
}
