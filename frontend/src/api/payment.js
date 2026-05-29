import request from '@/utils/request'

/**
 * 创建支付订单
 */
export function createPayment(data) {
  return request({
    url: '/api/payment/create',
    method: 'post',
    data
  })
}

/**
 * 查询支付状态
 */
export function queryPaymentStatus(params) {
  return request({
    url: '/api/payment/status',
    method: 'get',
    params
  })
}

/**
 * 模拟支付
 */
export function mockPayment(params) {
  return request({
    url: '/api/payment/mock',
    method: 'post',
    params
  })
}

/**
 * 支付宝同步回调
 */
export function alipayReturn(params) {
  return request({
    url: '/api/payment/return/alipay',
    method: 'get',
    params
  })
}
