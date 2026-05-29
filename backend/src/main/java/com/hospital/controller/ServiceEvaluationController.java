package com.hospital.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.EvaluationSubmitDTO;
import com.hospital.service.ServiceEvaluationService;
import com.hospital.utils.UserContext;
import com.hospital.vo.DoctorSatisfactionVO;
import com.hospital.vo.EvaluationDetailVO;
import com.hospital.vo.EvaluationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 服务评价控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/evaluation")
public class ServiceEvaluationController {

    @Autowired
    private ServiceEvaluationService evaluationService;

    // ==================== 患者端接口 ====================

    /**
     * 提交评价
     */
    @OperationLog("提交服务评价")
    @PostMapping("/submit")
    public Result<Void> submitEvaluation(@Validated @RequestBody EvaluationSubmitDTO dto) {
        evaluationService.submitEvaluation(dto);
        return Result.success("评价提交成功");
    }

    /**
     * 查看我的评价
     */
    @GetMapping("/my/{appointmentId}")
    public Result<EvaluationVO> getMyEvaluation(@PathVariable Long appointmentId) {
        EvaluationVO vo = evaluationService.getMyEvaluation(appointmentId);
        return Result.success(vo);
    }

    /**
     * 检查预约是否已评价
     */
    @GetMapping("/check/{appointmentId}")
    public Result<Boolean> checkEvaluated(@PathVariable Long appointmentId) {
        Boolean evaluated = evaluationService.checkEvaluated(appointmentId);
        return Result.success(evaluated);
    }

    /**
     * 批量检查预约是否已评价
     */
    @PostMapping("/check/batch")
    public Result<java.util.Map<Long, Boolean>> batchCheckEvaluated(@RequestBody java.util.List<Long> appointmentIds) {
        java.util.Map<Long, Boolean> result = evaluationService.batchCheckEvaluated(appointmentIds);
        return Result.success(result);
    }

    // ==================== 医生端接口 ====================

    /**
     * 获取医生评分
     */
    @GetMapping("/doctor/satisfaction")
    public Result<DoctorSatisfactionVO> getDoctorSatisfaction() {
        Long doctorId = UserContext.getUserId();
        DoctorSatisfactionVO vo = evaluationService.getDoctorSatisfaction(doctorId);
        return Result.success(vo);
    }

    // ==================== 管理员接口 ====================

    /**
     * 分页查询所有评价（含患者信息）
     */
    @GetMapping("/admin/list")
    public Result<IPage<EvaluationDetailVO>> listEvaluations(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        IPage<EvaluationDetailVO> page = evaluationService.listEvaluations(
                current, size, doctorId, patientId, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 删除评价（管理员）
     */
    @OperationLog("删除服务评价")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteEvaluation(@PathVariable Long id) {
        evaluationService.deleteEvaluation(id);
        return Result.success("删除成功");
    }
}
