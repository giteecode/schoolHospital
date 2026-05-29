package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.DepartmentDTO;
import com.hospital.vo.DepartmentStatisticsVO;
import com.hospital.vo.DepartmentVO;

import java.util.List;

/**
 * 科室服务接口
 */
public interface DepartmentService {

    /**
     * 创建科室
     */
    void createDepartment(DepartmentDTO departmentDTO);

    /**
     * 更新科室
     */
    void updateDepartment(Long id, DepartmentDTO departmentDTO);

    /**
     * 删除科室
     */
    void deleteDepartment(Long id);

    /**
     * 根据ID查询科室
     */
    DepartmentVO getDepartmentById(Long id);

    /**
     * 分页查询科室列表
     */
    Page<DepartmentVO> getDepartmentPage(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 查询所有正常状态的科室
     */
    List<DepartmentVO> getAllActiveDepartments();

    /**
     * 获取科室统计信息（包含医生数量）
     */
    List<DepartmentStatisticsVO> getDepartmentStatistics();
}
