import request from '@/utils/request'

/**
 * 获取会话列表
 */
export function getConversationList() {
  return request({
    url: '/api/chat/conversations',
    method: 'get'
  })
}

/**
 * 获取会话历史消息
 */
export function getConversationMessages(conversationId, page = 1, pageSize = 20) {
  return request({
    url: `/api/chat/conversations/${conversationId}/messages`,
    method: 'get',
    params: { page, pageSize }
  })
}

/**
 * 发送消息
 */
export function sendMessage(data) {
  return request({
    url: '/api/chat/messages',
    method: 'post',
    data
  })
}

/**
 * 标记会话已读
 */
export function markAsRead(conversationId) {
  return request({
    url: `/api/chat/conversations/${conversationId}/read`,
    method: 'put'
  })
}

/**
 * 创建或获取会话
 */
export function createOrGetConversation(data) {
  return request({
    url: '/api/chat/conversations',
    method: 'post',
    data
  })
}

/**
 * 获取未读消息总数
 */
export function getUnreadCount() {
  return request({
    url: '/api/chat/unread-count',
    method: 'get'
  })
}
