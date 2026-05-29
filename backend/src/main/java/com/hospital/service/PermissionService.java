package com.hospital.service;

import com.hospital.dto.PermissionDTO;
import com.hospital.vo.PermissionVO;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService {

    /**
     * 获取用户的所有权限编码
     */
    List<String> getUserPermissions(Long userId);

    /**
     * 检查用户是否拥有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);

    /**
     * 检查用户是否拥有任一权限
     */
    boolean hasAnyPermission(Long userId, String... permissionCodes);

    /**
     * 检查用户是否拥有所有权限
     */
    boolean hasAllPermissions(Long userId, String... permissionCodes);

    /**
     * 清除用户权限缓存
     */
    void clearUserPermissionCache(Long userId);

    /**
     * 批量清除用户权限缓存
     */
    void clearUserPermissionCacheBatch(List<Long> userIds);

    /**
     * 获取权限树（所有权限）
     */
    List<PermissionVO> getPermissionTree();

    /**
     * 获取用户的菜单树（仅菜单类型且启用的权限）
     */
    List<PermissionVO> getMenuTreeByUserId(Long userId);

    /**
     * 根据ID查询权限详情
     */
    PermissionVO getPermissionById(Long id);

    /**
     * 创建权限
     */
    void createPermission(PermissionDTO dto);

    /**
     * 更新权限
     */
    void updatePermission(Long id, PermissionDTO dto);

    /**
     * 删除权限
     */
    void deletePermission(Long id);
}
