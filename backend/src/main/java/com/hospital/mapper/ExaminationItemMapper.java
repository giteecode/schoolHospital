package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.ExaminationItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 检查项目Mapper接口
 */
@Mapper
public interface ExaminationItemMapper extends BaseMapper<ExaminationItem> {
}
