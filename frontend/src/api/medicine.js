import request from '@/utils/request'

/**
 * 分页查询药品列表
 */
export function getMedicinePage(params) {
  return request({
    url: '/api/medicine/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询药品
 */
export function getMedicineById(id) {
  return request({
    url: `/api/medicine/${id}`,
    method: 'get'
  })
}

/**
 * 创建药品
 */
export function createMedicine(data) {
  return request({
    url: '/api/medicine',
    method: 'post',
    data
  })
}

/**
 * 更新药品
 */
export function updateMedicine(id, data) {
  return request({
    url: `/api/medicine/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除药品
 */
export function deleteMedicine(id) {
  return request({
    url: `/api/medicine/${id}`,
    method: 'delete'
  })
}

/**
 * 查询所有启用的药品
 */
export function getAllActiveMedicines() {
  return request({
    url: '/api/medicine/active',
    method: 'get'
  })
}
