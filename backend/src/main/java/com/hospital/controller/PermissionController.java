package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.PermissionDTO;
import com.hospital.service.PermissionService;
import com.hospital.utils.UserContext;
import com.hospital.vo.PermissionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 获取权限树（所有权限）
     */
    @GetMapping("/tree")
    @RequirePermission("system:menu:view")
    public Result<List<PermissionVO>> getPermissionTree() {
        List<PermissionVO> tree = permissionService.getPermissionTree();
        return Result.success(tree);
    }

    /**
     * 获取当前用户的菜单树
     */
    @GetMapping("/menu-tree")
    public Result<List<PermissionVO>> getMenuTree() {
        Long userId = UserContext.getUserId();
        List<PermissionVO> menuTree = permissionService.getMenuTreeByUserId(userId);
        return Result.success(menuTree);
    }

    /**
     * 根据ID查询权限详情
     */
    @GetMapping("/{id}")
    @RequirePermission("system:menu:view")
    public Result<PermissionVO> getPermissionById(@PathVariable Long id) {
        PermissionVO permissionVO = permissionService.getPermissionById(id);
        return Result.success(permissionVO);
    }

    /**
     * 创建权限
     */
    @OperationLog("创建权限")
    @PostMapping
    @RequirePermission("system:menu:create")
    public Result<Void> createPermission(@Validated @RequestBody PermissionDTO permissionDTO) {
        permissionService.createPermission(permissionDTO);
        return Result.success("创建权限成功");
    }

    /**
     * 更新权限
     */
    @OperationLog("更新权限")
    @PutMapping("/{id}")
    @RequirePermission("system:menu:update")
    public Result<Void> updatePermission(@PathVariable Long id,
                                          @Validated @RequestBody PermissionDTO permissionDTO) {
        permissionService.updatePermission(id, permissionDTO);
        return Result.success("更新权限成功");
    }

    /**
     * 删除权限
     */
    @OperationLog("删除权限")
    @DeleteMapping("/{id}")
    @RequirePermission("system:menu:delete")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("删除权限成功");
    }
}
