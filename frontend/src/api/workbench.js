import request from '@/utils/request'

/**
 * 获取医生工作台统计数据
 */
export function getWorkbenchStatistics() {
  return request({
    url: '/api/doctor/workbench/statistics',
    method: 'get'
  })
}

/**
 * 获取候诊队列
 */
export function getWaitingQueue() {
  return request({
    url: '/api/doctor/workbench/waiting-queue',
    method: 'get'
  })
}

/**
 * 获取最近病历
 */
export function getRecentRecords(params) {
  return request({
    url: '/api/doctor/workbench/recent-records',
    method: 'get',
    params
  })
}

/**
 * 开始接诊
 */
export function startConsultation(appointmentId) {
  return request({
    url: `/api/doctor/workbench/start-consultation/${appointmentId}`,
    method: 'post'
  })
}

/**
 * 完成接诊
 */
export function completeConsultation(appointmentId) {
  return request({
    url: `/api/doctor/workbench/complete-consultation/${appointmentId}`,
    method: 'post'
  })
}
