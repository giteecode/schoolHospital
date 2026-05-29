import request from '@/utils/request'

/**
 * 分页查询操作日志
 */
export function getOperationLogList(params) {
  return request({
    url: '/api/system/operation-log/list',
    method: 'get',
    params
  })
}

/**
 * 查询操作日志详情
 */
export function getOperationLogDetail(id) {
  return request({
    url: `/api/system/operation-log/${id}`,
    method: 'get'
  })
}

/**
 * 批量删除操作日志
 */
export function deleteOperationLogs(ids) {
  return request({
    url: '/api/system/operation-log/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 清空操作日志
 */
export function clearOperationLogs() {
  return request({
    url: '/api/system/operation-log/clear',
    method: 'delete'
  })
}
