import request from '@/utils/request'

/**
 * 获取管理员仪表盘统计数据
 */
export function getDashboardStatistics() {
  return request({
    url: '/api/admin/dashboard/statistics',
    method: 'get'
  })
}
