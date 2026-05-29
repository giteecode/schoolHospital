package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.HealthLectureDTO;
import com.hospital.service.HealthLectureService;
import com.hospital.vo.HealthLectureVO;
import com.hospital.vo.LectureRegistrationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康讲座控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/health-lectures")
public class HealthLectureController {

    @Autowired
    private HealthLectureService healthLectureService;

    /**
     * 创建讲座
     */
    @OperationLog("创建健康讲座")
    @PostMapping
    @RequirePermission("health:lecture:create")
    public Result<Void> createLecture(@Validated @RequestBody HealthLectureDTO dto) {
        healthLectureService.createLecture(dto);
        return Result.success("创建讲座成功");
    }

    /**
     * 更新讲座
     */
    @OperationLog("更新健康讲座")
    @PutMapping("/{id}")
    @RequirePermission("health:lecture:update")
    public Result<Void> updateLecture(@PathVariable Long id, @Validated @RequestBody HealthLectureDTO dto) {
        healthLectureService.updateLecture(id, dto);
        return Result.success("更新讲座成功");
    }

    /**
     * 删除讲座
     */
    @OperationLog("删除健康讲座")
    @DeleteMapping("/{id}")
    @RequirePermission("health:lecture:delete")
    public Result<Void> deleteLecture(@PathVariable Long id) {
        healthLectureService.deleteLecture(id);
        return Result.success("删除讲座成功");
    }

    /**
     * 根据ID查询讲座
     */
    @GetMapping("/{id}")
    public Result<HealthLectureVO> getLectureById(@PathVariable Long id) {
        HealthLectureVO vo = healthLectureService.getLectureById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询讲座列表（患者端和管理端都可访问）
     */
    @GetMapping("/page")
    public Result<Page<HealthLectureVO>> getLecturePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<HealthLectureVO> page = healthLectureService.getLecturePage(pageNum, pageSize, keyword, status);
        return Result.success(page);
    }

    /**
     * 报名讲座
     */
    @OperationLog("报名健康讲座")
    @PostMapping("/{id}/register")
    public Result<Void> registerLecture(@PathVariable Long id, @RequestParam Long userId) {
        healthLectureService.registerLecture(id, userId);
        return Result.success("报名成功");
    }

    /**
     * 取消报名
     */
    @OperationLog("取消讲座报名")
    @DeleteMapping("/{id}/register")
    public Result<Void> cancelRegistration(@PathVariable Long id, @RequestParam Long userId) {
        healthLectureService.cancelRegistration(id, userId);
        return Result.success("取消报名成功");
    }

    /**
     * 获取讲座报名列表
     */
    @GetMapping("/{id}/registrations")
    @RequirePermission("health:lecture:registration")
    public Result<Page<LectureRegistrationVO>> getRegistrationList(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<LectureRegistrationVO> page = healthLectureService.getRegistrationList(id, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取我的报名
     */
    @GetMapping("/my-registrations")
    public Result<List<HealthLectureVO>> getMyRegistrations(@RequestParam Long userId) {
        List<HealthLectureVO> list = healthLectureService.getMyRegistrations(userId);
        return Result.success(list);
    }
}
