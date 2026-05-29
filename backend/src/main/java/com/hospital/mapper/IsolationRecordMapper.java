package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.IsolationRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 住院记录Mapper接口
 */
@Mapper
public interface IsolationRecordMapper extends BaseMapper<IsolationRecord> {
}
