package com.hospital.service;

import com.hospital.vo.DoctorWorkbenchStatisticsVO;
import com.hospital.vo.MedicalRecordVO;
import com.hospital.vo.WaitingQueueVO;

import java.util.List;

/**
 * 医生工作台服务接口
 */
public interface DoctorWorkbenchService {

    /**
     * 获取工作台统计数据
     */
    DoctorWorkbenchStatisticsVO getStatistics();

    /**
     * 获取待诊队列
     */
    List<WaitingQueueVO> getWaitingQueue();

    /**
     * 获取最近病历
     */
    List<MedicalRecordVO> getRecentRecords(Integer limit);

    /**
     * 开始接诊
     */
    void startConsultation(Long appointmentId);

    /**
     * 完成接诊
     */
    void completeConsultation(Long appointmentId);
}
