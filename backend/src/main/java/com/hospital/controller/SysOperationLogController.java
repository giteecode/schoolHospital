package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.SysOperationLog;
import com.hospital.service.SysOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/system/operation-log")
public class SysOperationLogController {

    @Autowired
    private SysOperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/list")
    public Result<PageResult<SysOperationLog>> getOperationLogList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        PageResult<SysOperationLog> result = operationLogService.getOperationLogList(
                page, pageSize, username, operation, status, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 查询操作日志详情
     */
    @GetMapping("/{id}")
    public Result<SysOperationLog> getOperationLogById(@PathVariable Long id) {
        SysOperationLog log = operationLogService.getOperationLogById(id);
        return Result.success(log);
    }

    /**
     * 批量删除操作日志
     */
    @DeleteMapping("/batch")
    @OperationLog("批量删除操作日志")
    public Result<Void> deleteOperationLogs(@RequestBody Long[] ids) {
        operationLogService.deleteOperationLogs(ids);
        return Result.success();
    }

    /**
     * 清空操作日志
     */
    @DeleteMapping("/clear")
    @OperationLog("清空操作日志")
    public Result<Void> clearOperationLogs() {
        operationLogService.clearOperationLogs();
        return Result.success();
    }
}
