import request from '@/utils/request'

/**
 * 创建处方
 */
export function createPrescription(data) {
  return request({
    url: '/api/prescription/create',
    method: 'post',
    data
  })
}

/**
 * 保存处方（创建或更新）
 */
export function savePrescription(data) {
  return request({
    url: '/api/prescription/create',
    method: 'post',
    data
  })
}

/**
 * 更新处方
 */
export function updatePrescription(id, data) {
  return request({
    url: '/api/prescription/update',
    method: 'put',
    data
  })
}

/**
 * 删除处方
 */
export function deletePrescription(id) {
  return request({
    url: `/api/prescription/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 获取处方详情
 */
export function getPrescriptionDetail(id) {
  return request({
    url: `/api/prescription/detail/${id}`,
    method: 'get'
  })
}

/**
 * 获取患者处方列表
 */
export function getPatientPrescriptions(patientId) {
  return request({
    url: `/api/prescription/patient/${patientId}`,
    method: 'get'
  })
}

/**
 * 获取医生的处方列表
 */
export function getDoctorPrescriptions(params) {
  return request({
    url: '/api/prescription/my-prescriptions',
    method: 'get',
    params
  })
}

/**
 * 获取病历的处方列表
 */
export function getMedicalRecordPrescriptions(medicalRecordId) {
  return request({
    url: `/api/prescription/medical-record/${medicalRecordId}`,
    method: 'get'
  })
}

/**
 * 搜索处方
 */
export function searchPrescriptions(params) {
  return request({
    url: '/api/prescription/search',
    method: 'get',
    params
  })
}

/**
 * 分页查询处方
 */
export function getPrescriptionPage(params) {
  return request({
    url: '/api/prescription/page',
    method: 'get',
    params
  })
}

/**
 * 获取处方统计
 */
export function getPrescriptionStatistics(params) {
  return request({
    url: '/api/prescription/statistics',
    method: 'get',
    params
  })
}

/**
 * 获取可用药品列表
 */
export function getAvailableMedicines(keyword) {
  return request({
    url: '/api/prescription/available-medicines',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 管理员查询处方列表
 */
export function getAdminPrescriptions(params) {
  return request({
    url: '/api/prescription/admin/list',
    method: 'get',
    params
  })
}
