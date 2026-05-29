import request from '@/utils/request'

/**
 * 获取医生的待诊队列
 */
export function getDoctorQueue(doctorId) {
  return request({
    url: `/api/queue/doctor/${doctorId}`,
    method: 'get'
  })
}

/**
 * 呼叫下一位患者
 */
export function callNextPatient(doctorId) {
  return request({
    url: `/api/queue/call/${doctorId}`,
    method: 'post'
  })
}

/**
 * 完成当前患者就诊
 */
export function completeConsultation(queueId) {
  return request({
    url: `/api/queue/${queueId}/complete`,
    method: 'put'
  })
}

/**
 * 获取队列统计信息
 */
export function getQueueStats(doctorId) {
  return request({
    url: `/api/queue/stats/${doctorId}`,
    method: 'get'
  })
}
