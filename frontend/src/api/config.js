import request from '@/utils/request'

/**
 * 获取系统配置
 */
export function getSystemConfig(configType) {
  return request({
    url: `/api/config/${configType}`,
    method: 'get'
  })
}

/**
 * 保存系统配置
 */
export function saveSystemConfig(configType, data) {
  return request({
    url: `/api/config/${configType}`,
    method: 'put',
    data
  })
}

/**
 * 获取所有配置
 */
export function getAllConfigs() {
  return request({
    url: '/api/config/all',
    method: 'get'
  })
}
