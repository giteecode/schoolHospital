package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.DoctorInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生信息Mapper接口
 */
@Mapper
public interface DoctorInfoMapper extends BaseMapper<DoctorInfo> {
}
