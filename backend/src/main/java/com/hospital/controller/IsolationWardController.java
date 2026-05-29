package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.IsolationWardDTO;
import com.hospital.service.IsolationWardService;
import com.hospital.vo.IsolationWardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 住院病房控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/isolation-wards")
public class IsolationWardController {

    @Autowired
    private IsolationWardService isolationWardService;

    /**
     * 创建病房
     */
    @OperationLog("创建住院病房")
    @PostMapping
    @RequirePermission("isolation:ward:create")
    public Result<Void> createWard(@Validated @RequestBody IsolationWardDTO dto) {
        isolationWardService.createWard(dto);
        return Result.success("创建病房成功");
    }

    /**
     * 更新病房
     */
    @OperationLog("更新住院病房")
    @PutMapping("/{id}")
    @RequirePermission("isolation:ward:update")
    public Result<Void> updateWard(@PathVariable Long id, @Validated @RequestBody IsolationWardDTO dto) {
        isolationWardService.updateWard(id, dto);
        return Result.success("更新病房成功");
    }

    /**
     * 删除病房
     */
    @OperationLog("删除住院病房")
    @DeleteMapping("/{id}")
    @RequirePermission("isolation:ward:delete")
    public Result<Void> deleteWard(@PathVariable Long id) {
        isolationWardService.deleteWard(id);
        return Result.success("删除病房成功");
    }

    /**
     * 根据ID查询病房
     */
    @GetMapping("/{id}")
    public Result<IsolationWardVO> getWardById(@PathVariable Long id) {
        IsolationWardVO vo = isolationWardService.getWardById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询病房列表
     */
    @GetMapping("/page")
    @RequirePermission("isolation:ward:view")
    public Result<Page<IsolationWardVO>> getWardPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer wardType) {
        Page<IsolationWardVO> page = isolationWardService.getWardPage(pageNum, pageSize, keyword, status, wardType);
        return Result.success(page);
    }

    /**
     * 获取可用病房列表
     */
    @GetMapping("/available")
    public Result<List<IsolationWardVO>> getAvailableWards(@RequestParam(required = false) Integer wardType) {
        List<IsolationWardVO> list = isolationWardService.getAvailableWards(wardType);
        return Result.success(list);
    }
}
