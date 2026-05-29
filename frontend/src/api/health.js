import request from '@/utils/request'

/**
 * 获取最新健康资讯
 */
export function getLatestArticles(params) {
  return request({
    url: '/api/health-articles/latest',
    method: 'get',
    params
  })
}

/**
 * 分页查询健康资讯
 */
export function getHealthArticlePage(params) {
  return request({
    url: '/api/health-articles/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID获取文章详情
 */
export function getHealthArticleById(id) {
  return request({
    url: `/api/health-articles/${id}`,
    method: 'get'
  })
}

/**
 * 增加浏览量
 */
export function incrementViewCount(id) {
  return request({
    url: `/api/health-articles/${id}/view`,
    method: 'put'
  })
}

/**
 * 新增健康资讯
 */
export function createHealthArticle(data) {
  return request({
    url: '/api/health-articles',
    method: 'post',
    data
  })
}

/**
 * 更新健康资讯
 */
export function updateHealthArticle(id, data) {
  return request({
    url: `/api/health-articles/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除健康资讯
 */
export function deleteHealthArticle(id) {
  return request({
    url: `/api/health-articles/${id}`,
    method: 'delete'
  })
}
