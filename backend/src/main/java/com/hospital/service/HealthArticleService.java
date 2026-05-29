package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.HealthArticle;
import com.hospital.vo.HealthArticleVO;

import java.util.List;
import java.util.Map;

/**
 * 健康资讯服务接口
 */
public interface HealthArticleService extends IService<HealthArticle> {

    /**
     * 获取最新文章列表
     *
     * @param pageSize 每页数量
     * @return 文章列表
     */
    List<HealthArticleVO> getLatestArticles(Integer pageSize);

    /**
     * 分页查询文章列表
     *
     * @param page 页码
     * @param size 每页数量
     * @param keyword 关键词
     * @param category 分类
     * @param status 状态
     * @return 分页结果
     */
    Map<String, Object> getArticlePage(Integer page, Integer size, String keyword, String category, Integer status);

    /**
     * 根据ID获取文章详情
     *
     * @param id 文章ID
     * @return 文章详情
     */
    HealthArticleVO getArticleById(Long id);

    /**
     * 增加浏览次数
     *
     * @param id 文章ID
     */
    void incrementViewCount(Long id);
}
