package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.service.AdminDashboardService;
import com.hospital.vo.AdminDashboardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员仪表盘控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    /**
     * 获取管理员仪表盘统计数据
     */
    @GetMapping("/statistics")
    public Result<AdminDashboardVO> getDashboardStatistics() {
        log.info("获取管理员仪表盘统计数据");
        AdminDashboardVO statistics = adminDashboardService.getDashboardStatistics();
        return Result.success(statistics);
    }
}
