package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.LectureRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 讲座报名Mapper接口
 */
@Mapper
public interface LectureRegistrationMapper extends BaseMapper<LectureRegistration> {

    /**
     * 根据讲座ID和用户ID查询报名记录
     */
    LectureRegistration selectByLectureIdAndUserId(@Param("lectureId") Long lectureId, @Param("userId") Long userId);
}
