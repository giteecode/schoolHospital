package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.service.QueueService;
import com.hospital.vo.QueueVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 排队队列控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    @Autowired
    private QueueService queueService;

    /**
     * 获取医生的排队队列
     */
    @GetMapping("/doctor/{doctorId}")
    public Result<List<QueueVO>> getDoctorQueue(@PathVariable Long doctorId) {
        List<QueueVO> queue = queueService.getDoctorQueue(doctorId);
        return Result.success(queue);
    }

    /**
     * 叫号
     */
    @OperationLog("叫号")
    @PutMapping("/{queueId}/call")
    public Result<Void> callQueue(@PathVariable Long queueId) {
        queueService.callQueue(queueId);
        return Result.success("叫号成功");
    }

    /**
     * 完成就诊
     */
    @OperationLog("完成就诊")
    @PutMapping("/{queueId}/complete")
    public Result<Void> completeQueue(@PathVariable Long queueId) {
        queueService.completeQueue(queueId);
        return Result.success("完成就诊");
    }
}
