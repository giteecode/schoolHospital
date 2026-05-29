import request from '@/utils/request'

/**
 * 分页查询订单列表
 */
export function getPaymentOrderList(params) {
  return request({
    url: '/api/admin/payment-orders',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情
 */
export function getPaymentOrderDetail(id) {
  return request({
    url: `/api/admin/payment-orders/${id}`,
    method: 'get'
  })
}

/**
 * 关闭订单
 */
export function closePaymentOrder(id) {
  return request({
    url: `/api/admin/payment-orders/${id}/close`,
    method: 'put'
  })
}

/**
 * 退款处理
 */
export function refundPaymentOrder(id) {
  return request({
    url: `/api/admin/payment-orders/${id}/refund`,
    method: 'put'
  })
}
