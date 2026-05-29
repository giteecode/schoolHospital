package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.annotation.RequirePermission;
import com.hospital.common.Result;
import com.hospital.dto.ChangePasswordDTO;
import com.hospital.dto.UserCreateDTO;
import com.hospital.dto.UserUpdateDTO;
import com.hospital.service.UserService;
import com.hospital.utils.UserContext;
import com.hospital.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 创建用户
     */
    @OperationLog("创建用户")
    @PostMapping
    @RequirePermission("system:user:manage")
    public Result<Void> createUser(@Validated @RequestBody UserCreateDTO userCreateDTO) {
        userService.createUser(userCreateDTO);
        return Result.success("创建用户成功");
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    public Result<Page<UserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<UserVO> page = userService.getUserPage(pageNum, pageSize, userType, status, keyword);
        return Result.success(page);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     */
    @OperationLog("更新用户信息")
    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id,
                                    @Validated @RequestBody UserUpdateDTO userUpdateDTO) {
        userService.updateUser(id, userUpdateDTO);
        return Result.success("更新用户信息成功");
    }

    /**
     * 切换用户状态
     */
    @OperationLog("切换用户状态")
    @PutMapping("/{id}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long id,
                                          @RequestBody StatusDTO statusDTO) {
        userService.toggleUserStatus(id, statusDTO.getStatus());
        return Result.success("切换用户状态成功");
    }

    /**
     * 重置用户密码
     */
    @OperationLog("重置用户密码")
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("重置密码成功，新密码为：123456");
    }

    /**
     * 为用户分配角色
     */
    @OperationLog("分配用户角色")
    @PutMapping("/{id}/roles")
    @RequirePermission("system:user:manage")
    public Result<Void> assignRoles(@PathVariable Long id,
                                     @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return Result.success("分配角色成功");
    }

    /**
     * 获取用户的角色列表
     */
    @GetMapping("/{id}/roles")
    @RequirePermission("system:user:manage")
    public Result<List<Long>> getUserRoles(@PathVariable Long id) {
        List<Long> roleIds = userService.getUserRoles(id);
        return Result.success(roleIds);
    }

    /**
     * 获取当前用户个人信息
     */
    @GetMapping("/profile")
    public Result<UserVO> getProfile() {
        Long userId = UserContext.getUserId();
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 更新当前用户个人信息
     */
    @OperationLog("更新个人信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Validated @RequestBody UserUpdateDTO userUpdateDTO) {
        Long userId = UserContext.getUserId();
        userService.updateUser(userId, userUpdateDTO);
        return Result.success("更新个人信息成功");
    }

    /**
     * 修改密码
     */
    @OperationLog("修改密码")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO changePasswordDTO) {
        Long userId = UserContext.getUserId();
        userService.changePassword(userId, changePasswordDTO);
        return Result.success("修改密码成功");
    }

    /**
     * 删除用户
     */
    @OperationLog("删除用户")
    @DeleteMapping("/{id}")
    @RequirePermission("system:user:manage")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除用户成功");
    }

    /**
     * 状态DTO（内部类）
     */
    @lombok.Data
    private static class StatusDTO {
        private Integer status;
    }
}
