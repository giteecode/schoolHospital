package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.ExaminationItemDTO;
import com.hospital.service.ExaminationItemService;
import com.hospital.vo.ExaminationItemVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检查项目管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/examination-item")
public class ExaminationItemController {

    @Autowired
    private ExaminationItemService examinationItemService;

    /**
     * 创建检查项目
     */
    @OperationLog("创建检查项目")
    @PostMapping
    public Result<Void> createExaminationItem(@Validated @RequestBody ExaminationItemDTO dto) {
        examinationItemService.createExaminationItem(dto);
        return Result.success("创建检查项目成功");
    }

    /**
     * 更新检查项目
     */
    @OperationLog("更新检查项目")
    @PutMapping("/{id}")
    public Result<Void> updateExaminationItem(@PathVariable Long id,
                                               @Validated @RequestBody ExaminationItemDTO dto) {
        examinationItemService.updateExaminationItem(id, dto);
        return Result.success("更新检查项目成功");
    }

    /**
     * 删除检查项目
     */
    @OperationLog("删除检查项目")
    @DeleteMapping("/{id}")
    public Result<Void> deleteExaminationItem(@PathVariable Long id) {
        examinationItemService.deleteExaminationItem(id);
        return Result.success("删除检查项目成功");
    }

    /**
     * 根据ID查询检查项目
     */
    @GetMapping("/{id}")
    public Result<ExaminationItemVO> getExaminationItemById(@PathVariable Long id) {
        ExaminationItemVO vo = examinationItemService.getExaminationItemById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询检查项目列表
     */
    @GetMapping("/page")
    public Result<Page<ExaminationItemVO>> getExaminationItemPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer itemType,
            @RequestParam(required = false) String category) {
        Page<ExaminationItemVO> page = examinationItemService.getExaminationItemPage(pageNum, pageSize, keyword, itemType, category);
        return Result.success(page);
    }

    /**
     * 查询所有启用的检查项目
     */
    @GetMapping("/active")
    public Result<List<ExaminationItemVO>> getAllActiveExaminationItems() {
        List<ExaminationItemVO> items = examinationItemService.getAllActiveExaminationItems();
        return Result.success(items);
    }

    /**
     * 根据类型查询启用的检查项目
     */
    @GetMapping("/active/type/{itemType}")
    public Result<List<ExaminationItemVO>> getActiveExaminationItemsByType(@PathVariable Integer itemType) {
        List<ExaminationItemVO> items = examinationItemService.getActiveExaminationItemsByType(itemType);
        return Result.success(items);
    }
}
