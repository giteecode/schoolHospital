package com.hospital.service;

import com.hospital.vo.AdminDashboardVO;

/**
 * 管理员仪表盘服务接口
 */
public interface AdminDashboardService {

    /**
     * 获取管理员仪表盘统计数据
     */
    AdminDashboardVO getDashboardStatistics();
}
