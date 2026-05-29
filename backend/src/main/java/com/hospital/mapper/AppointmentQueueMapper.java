package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.AppointmentQueue;
import org.apache.ibatis.annotations.Mapper;

/**
 * 就诊队列Mapper接口
 */
@Mapper
public interface AppointmentQueueMapper extends BaseMapper<AppointmentQueue> {
}
