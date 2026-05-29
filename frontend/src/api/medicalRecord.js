import request from '@/utils/request'

/**
 * 创建病历
 */
export function createMedicalRecord(data) {
  return request({
    url: '/api/medical-record/create',
    method: 'post',
    data
  })
}

/**
 * 保存病历（创建或更新）
 */
export function saveMedicalRecord(data) {
  return request({
    url: '/api/medical-record/create',
    method: 'post',
    data
  })
}

/**
 * 更新病历
 */
export function updateMedicalRecord(data) {
  return request({
    url: '/api/medical-record/update',
    method: 'put',
    data
  })
}

/**
 * 提交病历
 */
export function submitMedicalRecord(id) {
  return request({
    url: `/api/medical-record/submit/${id}`,
    method: 'post'
  })
}

/**
 * 获取病历详情
 */
export function getMedicalRecordDetail(id) {
  return request({
    url: `/api/medical-record/detail/${id}`,
    method: 'get'
  })
}

/**
 * 获取患者病历列表
 */
export function getPatientMedicalRecords(patientId) {
  return request({
    url: `/api/medical-record/patient-history/${patientId}`,
    method: 'get'
  })
}

/**
 * 获取医生的病历列表（我的病历）
 */
export function getDoctorMedicalRecords(params) {
  return request({
    url: '/api/medical-record/my-records',
    method: 'get',
    params
  })
}

/**
 * 管理员查询病历列表
 */
export function getAdminMedicalRecords(params) {
  return request({
    url: '/api/medical-record/admin/list',
    method: 'get',
    params
  })
}

/**
 * 删除病历
 */
export function deleteMedicalRecord(id) {
  return request({
    url: `/api/medical-record/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 获取病历统计数据
 */
export function getMedicalRecordStatistics() {
  return request({
    url: '/api/medical-record/statistics',
    method: 'get'
  })
}
