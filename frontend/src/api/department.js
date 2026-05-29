import request from '@/utils/request'

/**
 * 分页查询科室列表
 */
export function getDepartmentPage(params) {
  return request({
    url: '/api/department/page',
    method: 'get',
    params
  })
}

/**
 * 查询所有启用的科室
 */
export function getAllActiveDepartments() {
  return request({
    url: '/api/department/active',
    method: 'get'
  })
}

/**
 * 查询科室列表（别名，用于兼容）
 */
export function getDepartmentList() {
  return getAllActiveDepartments()
}

/**
 * 根据ID查询科室
 */
export function getDepartmentById(id) {
  return request({
    url: `/api/department/${id}`,
    method: 'get'
  })
}

/**
 * 创建科室
 */
export function createDepartment(data) {
  return request({
    url: '/api/department',
    method: 'post',
    data
  })
}

/**
 * 更新科室
 */
export function updateDepartment(id, data) {
  return request({
    url: `/api/department/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除科室
 */
export function deleteDepartment(id) {
  return request({
    url: `/api/department/${id}`,
    method: 'delete'
  })
}

/**
 * 获取科室统计信息（包含医生数量）
 */
export function getDepartmentStatistics() {
  return request({
    url: '/api/department/statistics',
    method: 'get'
  })
}
