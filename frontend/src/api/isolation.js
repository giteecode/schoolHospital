import request from '@/utils/request'

/**
 * 分页查询住院病房
 */
export function getIsolationWardPage(params) {
  return request({
    url: '/api/isolation-wards/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取病房详情
 */
export function getIsolationWardById(id) {
  return request({
    url: `/api/isolation-wards/${id}`,
    method: 'get'
  })
}

/**
 * 新增住院病房
 */
export function createIsolationWard(data) {
  return request({
    url: '/api/isolation-wards',
    method: 'post',
    data
  })
}

/**
 * 更新住院病房
 */
export function updateIsolationWard(id, data) {
  return request({
    url: `/api/isolation-wards/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除住院病房
 */
export function deleteIsolationWard(id) {
  return request({
    url: `/api/isolation-wards/${id}`,
    method: 'delete'
  })
}

/**
 * 获取可用病房列表
 */
export function getAvailableWards(params) {
  return request({
    url: '/api/isolation-wards/available',
    method: 'get',
    params
  })
}

/**
 * 分页查询住院记录
 */
export function getIsolationRecordPage(params) {
  return request({
    url: '/api/isolation-records/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取记录详情
 */
export function getIsolationRecordById(id) {
  return request({
    url: `/api/isolation-records/${id}`,
    method: 'get'
  })
}

/**
 * 新增住院记录
 */
export function createIsolationRecord(data) {
  return request({
    url: '/api/isolation-records',
    method: 'post',
    data
  })
}

/**
 * 更新住院记录
 */
export function updateIsolationRecord(id, data) {
  return request({
    url: `/api/isolation-records/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除住院记录
 */
export function deleteIsolationRecord(id) {
  return request({
    url: `/api/isolation-records/${id}`,
    method: 'delete'
  })
}

/**
 * 办理入住
 */
export function admitPatient(id) {
  return request({
    url: `/api/isolation-records/${id}/admit`,
    method: 'put'
  })
}

/**
 * 办理出院
 */
export function dischargePatient(id, data) {
  return request({
    url: `/api/isolation-records/${id}/discharge`,
    method: 'put',
    data
  })
}

/**
 * 获取患者住院历史
 */
export function getPatientRecords(patientId) {
  return request({
    url: `/api/isolation-records/patient/${patientId}`,
    method: 'get'
  })
}

/**
 * 获取患者列表（用于下拉选择）
 */
export function getPatientList() {
  return request({
    url: '/api/isolation-records/patients',
    method: 'get'
  })
}

/**
 * 获取医生列表（用于下拉选择）
 */
export function getDoctorList() {
  return request({
    url: '/api/isolation-records/doctors',
    method: 'get'
  })
}
