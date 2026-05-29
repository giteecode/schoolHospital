import request from '@/utils/request'

/**
 * 分页查询健康讲座
 */
export function getHealthLecturePage(params) {
  return request({
    url: '/api/health-lectures/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取讲座详情
 */
export function getHealthLectureById(id) {
  return request({
    url: `/api/health-lectures/${id}`,
    method: 'get'
  })
}

/**
 * 新增健康讲座
 */
export function createHealthLecture(data) {
  return request({
    url: '/api/health-lectures',
    method: 'post',
    data
  })
}

/**
 * 更新健康讲座
 */
export function updateHealthLecture(id, data) {
  return request({
    url: `/api/health-lectures/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除健康讲座
 */
export function deleteHealthLecture(id) {
  return request({
    url: `/api/health-lectures/${id}`,
    method: 'delete'
  })
}

/**
 * 报名讲座
 */
export function registerLecture(id, userId) {
  return request({
    url: `/api/health-lectures/${id}/register`,
    method: 'post',
    params: { userId }
  })
}

/**
 * 取消报名
 */
export function cancelRegistration(id, userId) {
  return request({
    url: `/api/health-lectures/${id}/register`,
    method: 'delete',
    params: { userId }
  })
}

/**
 * 获取讲座报名列表
 */
export function getLectureRegistrations(id, params) {
  return request({
    url: `/api/health-lectures/${id}/registrations`,
    method: 'get',
    params
  })
}

/**
 * 获取我的报名
 */
export function getMyRegistrations(userId) {
  return request({
    url: '/api/health-lectures/my-registrations',
    method: 'get',
    params: { userId }
  })
}
