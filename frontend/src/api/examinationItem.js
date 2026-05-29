import request from '@/utils/request'

/**
 * 获取检查项目分页列表
 */
export function getExaminationItemPage(params) {
  return request({
    url: '/api/examination-item/page',
    method: 'get',
    params
  })
}

/**
 * 创建检查项目
 */
export function createExaminationItem(data) {
  return request({
    url: '/api/examination-item',
    method: 'post',
    data
  })
}

/**
 * 更新检查项目
 */
export function updateExaminationItem(id, data) {
  return request({
    url: `/api/examination-item/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除检查项目
 */
export function deleteExaminationItem(id) {
  return request({
    url: `/api/examination-item/${id}`,
    method: 'delete'
  })
}

/**
 * 根据ID查询检查项目
 */
export function getExaminationItemById(id) {
  return request({
    url: `/api/examination-item/${id}`,
    method: 'get'
  })
}

/**
 * 获取所有启用的检查项目
 */
export function getAllActiveExaminationItems() {
  return request({
    url: '/api/examination-item/active',
    method: 'get'
  })
}

/**
 * 根据类型获取启用的检查项目
 */
export function getActiveExaminationItemsByType(itemType) {
  return request({
    url: `/api/examination-item/active/type/${itemType}`,
    method: 'get'
  })
}
