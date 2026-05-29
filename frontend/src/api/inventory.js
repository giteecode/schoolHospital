import request from '@/utils/request'

/**
 * 分页查询库存列表
 */
export function getInventoryPage(params) {
  return request({
    url: '/api/inventory/page',
    method: 'get',
    params
  })
}

/**
 * 根据药品ID查询库存
 */
export function getInventoryByMedicineId(medicineId) {
  return request({
    url: `/api/inventory/medicine/${medicineId}`,
    method: 'get'
  })
}

/**
 * 更新库存（入库/出库/调整）
 */
export function updateInventory(data) {
  return request({
    url: '/api/inventory/change',
    method: 'post',
    data
  })
}

/**
 * 更新库存配置（最小库存、仓库位置）
 */
export function updateInventoryConfig(data) {
  return request({
    url: '/api/inventory/config',
    method: 'post',
    data
  })
}

/**
 * 查询库存变动日志
 */
export function getInventoryLogs(medicineId, params) {
  return request({
    url: `/api/inventory/logs/${medicineId}`,
    method: 'get',
    params
  })
}

/**
 * 获取库存预警列表
 */
export function getInventoryAlerts() {
  return request({
    url: '/api/inventory/alerts',
    method: 'get'
  })
}

/**
 * 获取预警数量
 */
export function getAlertCount() {
  return request({
    url: '/api/inventory/alert-count',
    method: 'get'
  })
}
