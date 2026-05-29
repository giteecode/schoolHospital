import request from '@/utils/request'

/**
 * 创建检查
 */
export function createExamination(data) {
  return request({
    url: '/api/examinations',
    method: 'post',
    data
  })
}

/**
 * 批量创建检查
 */
export function batchCreateExaminations(data) {
  return request({
    url: '/api/examinations/batch',
    method: 'post',
    data
  })
}

/**
 * 查询病历的检查列表
 */
export function getExaminationsByMedicalRecord(medicalRecordId) {
  return request({
    url: `/api/examinations/medical-record/${medicalRecordId}`,
    method: 'get'
  })
}

/**
 * 查询患者的检查列表
 */
export function getExaminationsByPatient(patientId) {
  return request({
    url: `/api/examinations/patient/${patientId}`,
    method: 'get'
  })
}

/**
 * 获取患者检查列表（别名）
 */
export function getPatientExaminations(patientId) {
  return getExaminationsByPatient(patientId)
}

/**
 * 查询检查详情
 */
export function getExaminationDetail(id) {
  return request({
    url: `/api/examinations/${id}`,
    method: 'get'
  })
}

/**
 * 删除检查
 */
export function deleteExamination(id) {
  return request({
    url: `/api/examinations/${id}`,
    method: 'delete'
  })
}

/**
 * 管理员分页查询检查列表
 */
export function getExaminationPage(params) {
  return request({
    url: '/api/examinations/admin/page',
    method: 'get',
    params
  })
}

/**
 * 更新检查结果
 */
export function updateExaminationResult(id, examResult) {
  return request({
    url: `/api/examinations/${id}/result`,
    method: 'put',
    params: { examResult }
  })
}
