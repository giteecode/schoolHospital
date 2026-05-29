package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.service.DoctorWorkbenchService;
import com.hospital.vo.DoctorWorkbenchStatisticsVO;
import com.hospital.vo.MedicalRecordVO;
import com.hospital.vo.WaitingQueueVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生工作台控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/doctor/workbench")
public class DoctorWorkbenchController {

    @Autowired
    private DoctorWorkbenchService workbenchService;

    /**
     * 获取工作台统计数据
     */
    @GetMapping("/statistics")
    public Result<DoctorWorkbenchStatisticsVO> getStatistics() {
        DoctorWorkbenchStatisticsVO vo = workbenchService.getStatistics();
        return Result.success(vo);
    }

    /**
     * 获取待诊队列
     */
    @GetMapping("/waiting-queue")
    public Result<List<WaitingQueueVO>> getWaitingQueue() {
        List<WaitingQueueVO> queue = workbenchService.getWaitingQueue();
        return Result.success(queue);
    }

    /**
     * 获取最近病历
     */
    @GetMapping("/recent-records")
    public Result<List<MedicalRecordVO>> getRecentRecords(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<MedicalRecordVO> records = workbenchService.getRecentRecords(limit);
        return Result.success(records);
    }

    /**
     * 开始接诊
     */
    @OperationLog("开始接诊")
    @PostMapping("/start-consultation/{appointmentId}")
    public Result<Void> startConsultation(@PathVariable Long appointmentId) {
        workbenchService.startConsultation(appointmentId);
        return Result.success("开始接诊成功");
    }

    /**
     * 完成接诊
     */
    @OperationLog("完成接诊")
    @PostMapping("/complete-consultation/{appointmentId}")
    public Result<Void> completeConsultation(@PathVariable Long appointmentId) {
        workbenchService.completeConsultation(appointmentId);
        return Result.success("完成接诊成功");
    }
}
