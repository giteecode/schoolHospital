package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.DoctorInfoDTO;
import com.hospital.vo.DoctorInfoVO;

import java.util.List;

/**
 * 医生信息服务接口
 */
public interface DoctorInfoService {

    /**
     * 创建医生信息
     */
    void createDoctorInfo(DoctorInfoDTO doctorInfoDTO);

    /**
     * 更新医生信息
     */
    void updateDoctorInfo(Long id, DoctorInfoDTO doctorInfoDTO);

    /**
     * 删除医生信息
     */
    void deleteDoctorInfo(Long id);

    /**
     * 根据ID查询医生信息
     */
    DoctorInfoVO getDoctorInfoById(Long id);

    /**
     * 分页查询医生信息列表
     */
    Page<DoctorInfoVO> getDoctorInfoPage(Integer pageNum, Integer pageSize, Long departmentId, String keyword);

    /**
     * 根据科室ID查询医生列表
     */
    List<DoctorInfoVO> getDoctorsByDepartmentId(Long departmentId);

    /**
     * 根据用户ID查询医生信息
     */
    DoctorInfoVO getDoctorInfoByUserId(Long userId);
}
