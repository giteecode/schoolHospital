package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.SysOperationLog;

/**
 * 操作日志服务接口
 */
public interface SysOperationLogService {

    /**
     * 分页查询操作日志
     */
    PageResult<SysOperationLog> getOperationLogList(Integer page, Integer pageSize,
                                                     String username, String operation,
                                                     Integer status, String startTime, String endTime);

    /**
     * 根据ID查询操作日志详情
     */
    SysOperationLog getOperationLogById(Long id);

    /**
     * 批量删除操作日志
     */
    void deleteOperationLogs(Long[] ids);

    /**
     * 清空操作日志
     */
    void clearOperationLogs();
}
