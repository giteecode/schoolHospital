package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.DischargeDTO;
import com.hospital.dto.IsolationRecordDTO;
import com.hospital.vo.DoctorInfoVO;
import com.hospital.vo.IsolationRecordVO;
import com.hospital.vo.UserVO;

import java.util.List;

/**
 * 住院记录服务接口
 */
public interface IsolationRecordService {

    /**
     * 创建住院记录
     */
    void createRecord(IsolationRecordDTO dto);

    /**
     * 更新记录
     */
    void updateRecord(Long id, IsolationRecordDTO dto);

    /**
     * 删除记录
     */
    void deleteRecord(Long id);

    /**
     * 根据ID查询记录
     */
    IsolationRecordVO getRecordById(Long id);

    /**
     * 分页查询记录列表
     */
    Page<IsolationRecordVO> getRecordPage(Integer pageNum, Integer pageSize, String keyword, Integer status, Long wardId, Long patientId);

    /**
     * 办理入住
     */
    void admitPatient(Long id);

    /**
     * 办理出院
     */
    void dischargePatient(Long id, DischargeDTO dto);

    /**
     * 获取患者住院历史
     */
    List<IsolationRecordVO> getPatientRecords(Long patientId);

    /**
     * 获取患者列表
     */
    List<UserVO> getPatientList();

    /**
     * 获取医生列表
     */
    List<DoctorInfoVO> getDoctorList();
}
