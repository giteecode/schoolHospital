package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.RoleDTO;
import com.hospital.entity.SysRole;
import com.hospital.entity.SysRolePermission;
import com.hospital.entity.SysUserRole;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.RoleMapper;
import com.hospital.mapper.RolePermissionMapper;
import com.hospital.mapper.UserRoleMapper;
import com.hospital.service.PermissionService;
import com.hospital.service.RoleService;
import com.hospital.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 */
@Slf4j
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PermissionService permissionService;

    @Override
    public Page<RoleVO> getRolePage(Integer pageNum, Integer pageSize, String keyword) {
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysRole::getRoleName, keyword)
                    .or()
                    .like(SysRole::getRoleCode, keyword));
        }

        wrapper.orderByDesc(SysRole::getCreateTime);
        Page<SysRole> rolePage = roleMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<RoleVO> voPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        List<RoleVO> voList = rolePage.getRecords().stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);

        // 查询角色的权限ID列表
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIdsByRoleId(id);
        vo.setPermissionIds(permissionIds);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRole(RoleDTO roleDTO) {
        // 检查角色编码是否已存在
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleDTO.getRoleCode());
        Long count = roleMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("角色编码已存在");
        }

        // 创建角色
        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);
        if (role.getStatus() == null) {
            role.setStatus(1); // 默认启用
        }
        roleMapper.insert(role);

        log.info("创建角色成功: roleCode={}, roleName={}", role.getRoleCode(), role.getRoleName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, RoleDTO roleDTO) {
        SysRole existRole = roleMapper.selectById(id);
        if (existRole == null) {
            throw new BusinessException("角色不存在");
        }

        // 如果修改了角色编码，检查新编码是否已存在
        if (!existRole.getRoleCode().equals(roleDTO.getRoleCode())) {
            LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRole::getRoleCode, roleDTO.getRoleCode());
            wrapper.ne(SysRole::getId, id);
            Long count = roleMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("角色编码已存在");
            }
        }

        // 更新角色
        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);
        role.setId(id);
        roleMapper.updateById(role);

        // 清除拥有该角色的所有用户的权限缓存
        List<Long> userIds = userRoleMapper.selectUserIdsByRoleId(id);
        if (!CollectionUtils.isEmpty(userIds)) {
            permissionService.clearUserPermissionCacheBatch(userIds);
        }

        log.info("更新角色成功: id={}, roleCode={}", id, role.getRoleCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 检查是否有用户使用该角色
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getRoleId, id);
        Long count = userRoleMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该角色下还有 " + count + " 个用户，无法删除");
        }

        // 删除角色（逻辑删除）
        roleMapper.deleteById(id);

        // 删除角色权限关联
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(SysRolePermission::getRoleId, id);
        rolePermissionMapper.delete(rpWrapper);

        log.info("删除角色成功: id={}, roleCode={}", id, role.getRoleCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleRoleStatus(Long id, Integer status) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        role.setStatus(status);
        roleMapper.updateById(role);

        // 清除拥有该角色的所有用户的权限缓存
        List<Long> userIds = userRoleMapper.selectUserIdsByRoleId(id);
        if (!CollectionUtils.isEmpty(userIds)) {
            permissionService.clearUserPermissionCacheBatch(userIds);
        }

        log.info("切换角色状态成功: id={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 1. 删除旧的角色权限关联
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(wrapper);

        // 2. 批量插入新的角色权限关联
        if (!CollectionUtils.isEmpty(permissionIds)) {
            List<SysRolePermission> list = permissionIds.stream()
                    .map(permissionId -> {
                        SysRolePermission rp = new SysRolePermission();
                        rp.setRoleId(roleId);
                        rp.setPermissionId(permissionId);
                        return rp;
                    })
                    .collect(Collectors.toList());

            // 批量插入
            list.forEach(rolePermissionMapper::insert);
        }

        // 3. 清除所有拥有该角色的用户的权限缓存
        List<Long> userIds = userRoleMapper.selectUserIdsByRoleId(roleId);
        if (!CollectionUtils.isEmpty(userIds)) {
            permissionService.clearUserPermissionCacheBatch(userIds);
        }

        log.info("为角色分配权限成功: roleId={}, permissionIds={}", roleId, permissionIds);
    }

    @Override
    public List<Long> getRolePermissions(Long roleId) {
        return rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
    }
}
