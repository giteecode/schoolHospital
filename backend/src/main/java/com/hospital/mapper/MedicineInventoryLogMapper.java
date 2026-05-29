package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.MedicineInventoryLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 药品库存变动日志Mapper
 */
@Mapper
public interface MedicineInventoryLogMapper extends BaseMapper<MedicineInventoryLog> {
}
