package com.hospital.service;

import com.hospital.vo.QueueVO;

import java.util.List;

/**
 * 排队队列服务接口
 */
public interface QueueService {

    /**
     * 获取医生的排队队列
     *
     * @param doctorId 医生ID
     * @return 排队队列列表
     */
    List<QueueVO> getDoctorQueue(Long doctorId);

    /**
     * 叫号
     *
     * @param queueId 队列ID
     */
    void callQueue(Long queueId);

    /**
     * 完成就诊
     *
     * @param queueId 队列ID
     */
    void completeQueue(Long queueId);
}
