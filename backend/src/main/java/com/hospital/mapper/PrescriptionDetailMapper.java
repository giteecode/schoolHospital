package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.PrescriptionDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 处方明细Mapper接口
 */
@Mapper
public interface PrescriptionDetailMapper extends BaseMapper<PrescriptionDetail> {
}
