package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.PageResult;
import com.hospital.entity.SysOperationLog;
import com.hospital.mapper.SysOperationLogMapper;
import com.hospital.service.SysOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * 操作日志服务实现类
 */
@Slf4j
@Service
public class SysOperationLogServiceImpl implements SysOperationLogService {

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public PageResult<SysOperationLog> getOperationLogList(Integer page, Integer pageSize,
                                                            String username, String operation,
                                                            Integer status, String startTime, String endTime) {
        Page<SysOperationLog> logPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();

        // 条件查询
        if (StringUtils.hasText(username)) {
            wrapper.like(SysOperationLog::getUsername, username);
        }
        if (StringUtils.hasText(operation)) {
            wrapper.like(SysOperationLog::getOperation, operation);
        }
        if (status != null) {
            wrapper.eq(SysOperationLog::getStatus, status);
        }
        if (StringUtils.hasText(startTime)) {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            wrapper.ge(SysOperationLog::getCreateTime, start);
        }
        if (StringUtils.hasText(endTime)) {
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            wrapper.le(SysOperationLog::getCreateTime, end);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysOperationLog::getCreateTime);

        Page<SysOperationLog> result = operationLogMapper.selectPage(logPage, wrapper);

        return new PageResult<>(result.getTotal(), result.getRecords(), page, pageSize);
    }

    @Override
    public SysOperationLog getOperationLogById(Long id) {
        return operationLogMapper.selectById(id);
    }

    @Override
    public void deleteOperationLogs(Long[] ids) {
        if (ids != null && ids.length > 0) {
            operationLogMapper.deleteBatchIds(Arrays.asList(ids));
            log.info("批量删除操作日志，数量: {}", ids.length);
        }
    }

    @Override
    public void clearOperationLogs() {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        operationLogMapper.delete(wrapper);
        log.info("清空所有操作日志");
    }
}
