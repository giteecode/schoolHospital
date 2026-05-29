package com.hospital.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.entity.HealthArticle;
import com.hospital.service.HealthArticleService;
import com.hospital.vo.HealthArticleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 健康资讯控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/health-articles")
public class HealthArticleController {

    @Autowired
    private HealthArticleService healthArticleService;

    /**
     * 获取最新文章列表
     */
    @GetMapping("/latest")
    public Result<List<HealthArticleVO>> getLatestArticles(
            @RequestParam(defaultValue = "3") Integer pageSize) {
        List<HealthArticleVO> articles = healthArticleService.getLatestArticles(pageSize);
        return Result.success(articles);
    }

    /**
     * 分页查询文章列表
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getArticlePage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        Map<String, Object> result = healthArticleService.getArticlePage(page, size, keyword, category, status);
        return Result.success(result);
    }

    /**
     * 根据ID获取文章详情
     */
    @GetMapping("/{id}")
    public Result<HealthArticleVO> getArticleById(@PathVariable Long id) {
        HealthArticleVO article = healthArticleService.getArticleById(id);
        return Result.success(article);
    }

    /**
     * 增加浏览量
     */
    @PutMapping("/{id}/view")
    public Result<Void> incrementViewCount(@PathVariable Long id) {
        healthArticleService.incrementViewCount(id);
        return Result.success("浏览量增加成功");
    }

    /**
     * 新增文章
     */
    @OperationLog("新增健康资讯")
    @PostMapping
    public Result<Void> createArticle(@RequestBody HealthArticle article) {
        if (article.getStatus() == 1) {
            article.setPublishTime(LocalDateTime.now());
        }
        healthArticleService.save(article);
        return Result.success("新增成功");
    }

    /**
     * 更新文章
     */
    @OperationLog("更新健康资讯")
    @PutMapping("/{id}")
    public Result<Void> updateArticle(@PathVariable Long id, @RequestBody HealthArticle article) {
        article.setId(id);
        if (article.getStatus() == 1 && article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        healthArticleService.updateById(article);
        return Result.success("更新成功");
    }

    /**
     * 删除文章
     */
    @OperationLog("删除健康资讯")
    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        healthArticleService.removeById(id);
        return Result.success("删除成功");
    }
}
