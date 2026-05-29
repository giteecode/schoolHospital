import request from '@/utils/request'

/**
 * 分页查询医生列表
 */
export function getDoctorPage(params) {
  return request({
    url: '/api/doctor/page',
    method: 'get',
    params
  })
}

/**
 * 根据科室ID查询医生列表
 */
export function getDoctorsByDepartment(departmentId) {
  return request({
    url: `/api/doctor/department/${departmentId}`,
    method: 'get'
  })
}

/**
 * 根据ID查询医生详情
 */
export function getDoctorById(id) {
  return request({
    url: `/api/doctor/${id}`,
    method: 'get'
  })
}

/**
 * 创建医生
 */
export function createDoctor(data) {
  return request({
    url: '/api/doctor',
    method: 'post',
    data
  })
}

/**
 * 更新医生信息
 */
export function updateDoctor(id, data) {
  return request({
    url: `/api/doctor/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除医生
 */
export function deleteDoctor(id) {
  return request({
    url: `/api/doctor/${id}`,
    method: 'delete'
  })
}

/**
 * 查询所有医生列表（用于下拉选择）
 */
export function getDoctorList(params) {
  return request({
    url: '/api/doctor/page',
    method: 'get',
    params: {
      pageNum: 1,
      pageSize: 1000,
      ...params
    }
  }).then(res => {
    // 返回records数组，兼容列表格式
    return res.records || []
  })
}
