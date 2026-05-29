package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.AiChatHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI对话历史Mapper接口
 */
@Mapper
public interface AiChatHistoryMapper extends BaseMapper<AiChatHistory> {
}
