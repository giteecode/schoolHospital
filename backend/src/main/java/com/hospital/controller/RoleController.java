package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.RoleDTO;
import com.hospital.service.RoleService;
import com.hospital.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/page")
    @RequirePermission("system:role:view")
    public Result<Page<RoleVO>> getRolePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<RoleVO> page = roleService.getRolePage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    /**
     * 根据ID查询角色详情
     */
    @GetMapping("/{id}")
    @RequirePermission("system:role:view")
    public Result<RoleVO> getRoleById(@PathVariable Long id) {
        RoleVO roleVO = roleService.getRoleById(id);
        return Result.success(roleVO);
    }

    /**
     * 创建角色
     */
    @OperationLog("创建角色")
    @PostMapping
    @RequirePermission("system:role:create")
    public Result<Void> createRole(@Validated @RequestBody RoleDTO roleDTO) {
        roleService.createRole(roleDTO);
        return Result.success("创建角色成功");
    }

    /**
     * 更新角色
     */
    @OperationLog("更新角色")
    @PutMapping("/{id}")
    @RequirePermission("system:role:update")
    public Result<Void> updateRole(@PathVariable Long id,
                                    @Validated @RequestBody RoleDTO roleDTO) {
        roleService.updateRole(id, roleDTO);
        return Result.success("更新角色成功");
    }

    /**
     * 删除角色
     */
    @OperationLog("删除角色")
    @DeleteMapping("/{id}")
    @RequirePermission("system:role:delete")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("删除角色成功");
    }

    /**
     * 切换角色状态
     */
    @OperationLog("切换角色状态")
    @PutMapping("/{id}/status")
    @RequirePermission("system:role:update")
    public Result<Void> toggleRoleStatus(@PathVariable Long id,
                                          @RequestBody StatusDTO statusDTO) {
        roleService.toggleRoleStatus(id, statusDTO.getStatus());
        return Result.success("切换角色状态成功");
    }

    /**
     * 为角色分配权限
     */
    @OperationLog("为角色分配权限")
    @PutMapping("/{id}/permissions")
    @RequirePermission("system:role:assign")
    public Result<Void> assignPermissions(@PathVariable Long id,
                                           @RequestBody PermissionIdsDTO permissionIdsDTO) {
        roleService.assignPermissions(id, permissionIdsDTO.getPermissionIds());
        return Result.success("分配权限成功");
    }

    /**
     * 获取角色的权限列表
     */
    @GetMapping("/{id}/permissions")
    @RequirePermission("system:role:view")
    public Result<List<Long>> getRolePermissions(@PathVariable Long id) {
        List<Long> permissionIds = roleService.getRolePermissions(id);
        return Result.success(permissionIds);
    }

    /**
     * 状态DTO（内部类）
     */
    @lombok.Data
    private static class StatusDTO {
        private Integer status;
    }

    /**
     * 权限ID列表DTO（内部类）
     */
    @lombok.Data
    private static class PermissionIdsDTO {
        private List<Long> permissionIds;
    }
}
