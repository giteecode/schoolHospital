package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.RoleDTO;
import com.hospital.vo.RoleVO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 分页查询角色列表
     */
    Page<RoleVO> getRolePage(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 根据ID查询角色详情（包含权限列表）
     */
    RoleVO getRoleById(Long id);

    /**
     * 创建角色
     */
    void createRole(RoleDTO roleDTO);

    /**
     * 更新角色
     */
    void updateRole(Long id, RoleDTO roleDTO);

    /**
     * 删除角色（逻辑删除）
     */
    void deleteRole(Long id);

    /**
     * 切换角色状态
     */
    void toggleRoleStatus(Long id, Integer status);

    /**
     * 为角色分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     */
    List<Long> getRolePermissions(Long roleId);
}
