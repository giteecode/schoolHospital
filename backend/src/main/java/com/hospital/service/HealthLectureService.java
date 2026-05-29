package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.HealthLectureDTO;
import com.hospital.vo.HealthLectureVO;
import com.hospital.vo.LectureRegistrationVO;

import java.util.List;

/**
 * 健康讲座服务接口
 */
public interface HealthLectureService {

    /**
     * 创建讲座
     */
    void createLecture(HealthLectureDTO dto);

    /**
     * 更新讲座
     */
    void updateLecture(Long id, HealthLectureDTO dto);

    /**
     * 删除讲座
     */
    void deleteLecture(Long id);

    /**
     * 根据ID查询讲座
     */
    HealthLectureVO getLectureById(Long id);

    /**
     * 分页查询讲座列表
     */
    Page<HealthLectureVO> getLecturePage(Integer pageNum, Integer pageSize, String keyword, Integer status);

    /**
     * 报名讲座
     */
    void registerLecture(Long lectureId, Long userId);

    /**
     * 取消报名
     */
    void cancelRegistration(Long lectureId, Long userId);

    /**
     * 获取讲座报名列表
     */
    Page<LectureRegistrationVO> getRegistrationList(Long lectureId, Integer pageNum, Integer pageSize);

    /**
     * 获取我的报名
     */
    List<HealthLectureVO> getMyRegistrations(Long userId);
}
