package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.MessageNotification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统通知Mapper
 */
@Mapper
public interface MessageNotificationMapper extends BaseMapper<MessageNotification> {
}
