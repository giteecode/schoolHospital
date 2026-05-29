import request from '@/utils/request'

/**
 * 获取我的通知列表
 */
export function getMyNotifications(params) {
  return request({
    url: '/api/notifications/my',
    method: 'get',
    params
  })
}

/**
 * 获取未读数量
 */
export function getUnreadCount() {
  return request({
    url: '/api/notifications/unread-count',
    method: 'get'
  })
}

/**
 * 标记为已读
 */
export function markAsRead(id) {
  return request({
    url: `/api/notifications/${id}/read`,
    method: 'put'
  })
}

/**
 * 一键已读
 */
export function markAllAsRead() {
  return request({
    url: '/api/notifications/mark-all-read',
    method: 'put'
  })
}
