import request from '@/utils/request'

/**
 * 获取排班列表（分页）
 */
export function getSchedulePage(params) {
  return request({
    url: '/api/schedule/page',
    method: 'get',
    params
  })
}

/**
 * 查询医生在指定日期范围内的排班
 */
export function getDoctorScheduleByDateRange(doctorId, startDate, endDate) {
  return request({
    url: `/api/schedule/doctor/${doctorId}`,
    method: 'get',
    params: { startDate, endDate }
  })
}

/**
 * 查询指定日期和时间段的可用排班
 */
export function getAvailableSchedules(params) {
  return request({
    url: '/api/schedule/available',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取排班详情
 */
export function getScheduleById(id) {
  return request({
    url: `/api/schedule/${id}`,
    method: 'get'
  })
}

/**
 * 创建排班
 */
export function createSchedule(data) {
  return request({
    url: '/api/schedule',
    method: 'post',
    data
  })
}

/**
 * 更新排班
 */
export function updateSchedule(id, data) {
  return request({
    url: `/api/schedule/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除排班
 */
export function deleteSchedule(id) {
  return request({
    url: `/api/schedule/${id}`,
    method: 'delete'
  })
}

/**
 * 同步Redis号源到数据库
 */
export function syncQuotaFromRedis(id) {
  return request({
    url: `/api/schedule/${id}/sync`,
    method: 'post'
  })
}
