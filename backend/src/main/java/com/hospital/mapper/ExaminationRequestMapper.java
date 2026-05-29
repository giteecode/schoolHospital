package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.ExaminationRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 检查申请Mapper
 */
@Mapper
public interface ExaminationRequestMapper extends BaseMapper<ExaminationRequest> {
}
