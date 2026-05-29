import request from '@/utils/request'

/**
 * 提交评价
 */
export function submitEvaluation(data) {
  return request({
    url: '/api/evaluation/submit',
    method: 'post',
    data
  })
}

/**
 * 查看我的评价
 */
export function getMyEvaluation(appointmentId) {
  return request({
    url: `/api/evaluation/my/${appointmentId}`,
    method: 'get'
  })
}

/**
 * 检查预约是否已评价
 */
export function checkEvaluated(appointmentId) {
  return request({
    url: `/api/evaluation/check/${appointmentId}`,
    method: 'get'
  })
}

/**
 * 批量检查预约是否已评价
 */
export function batchCheckEvaluated(appointmentIds) {
  return request({
    url: '/api/evaluation/check/batch',
    method: 'post',
    data: appointmentIds
  })
}

/**
 * 获取医生评分
 */
export function getDoctorSatisfaction() {
  return request({
    url: '/api/evaluation/doctor/satisfaction',
    method: 'get'
  })
}

/**
 * 分页查询所有评价（管理员）
 */
export function listEvaluations(params) {
  return request({
    url: '/api/evaluation/admin/list',
    method: 'get',
    params
  })
}

/**
 * 删除评价（管理员）
 */
export function deleteEvaluation(id) {
  return request({
    url: `/api/evaluation/admin/${id}`,
    method: 'delete'
  })
}

/**
 * 导出评价数据（管理员）
 */
export function exportEvaluations(params) {
  return request({
    url: '/api/evaluation/admin/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
