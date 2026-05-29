import request from '@/utils/request'

/**
 * 分页查询预约列表
 */
export function getAppointmentPage(params) {
  return request({
    url: '/api/appointment/page',
    method: 'get',
    params
  })
}

/**
 * 查询我的预约列表
 */
export function getMyAppointments(params) {
  return request({
    url: '/api/appointment/my',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询预约详情
 */
export function getAppointmentById(id) {
  return request({
    url: `/api/appointment/${id}`,
    method: 'get'
  })
}

/**
 * 创建预约
 */
export function createAppointment(data) {
  return request({
    url: '/api/appointment',
    method: 'post',
    data
  })
}

/**
 * 取消预约
 */
export function cancelAppointment(id, data) {
  return request({
    url: `/api/appointment/${id}/cancel`,
    method: 'post',
    data
  })
}

/**
 * 确认就诊
 */
export function confirmAppointment(id) {
  return request({
    url: `/api/appointment/${id}/confirm`,
    method: 'put'
  })
}

/**
 * 查询医生的预约列表
 */
export function getDoctorAppointments(params) {
  const { doctorId, ...otherParams } = params
  return request({
    url: `/api/appointment/doctor/${doctorId}`,
    method: 'get',
    params: otherParams
  })
}

/**
 * 查询预约详情（包含患者信息）
 */
export function getAppointmentDetail(id) {
  return request({
    url: `/api/appointment/${id}/detail`,
    method: 'get'
  })
}
