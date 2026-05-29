package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.MedicineInventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 药品库存Mapper
 */
@Mapper
public interface MedicineInventoryMapper extends BaseMapper<MedicineInventory> {
}
