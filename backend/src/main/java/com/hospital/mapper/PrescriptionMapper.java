package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 处方Mapper接口
 */
@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {

    /**
     * 获取指定日期的最大流水号
     * @param dateStr 日期字符串（yyyyMMdd格式）
     * @return 最大流水号
     */
    @Select("SELECT MAX(CAST(SUBSTRING(prescription_no, 11) AS UNSIGNED)) " +
            "FROM prescription " +
            "WHERE prescription_no LIKE CONCAT('RX', #{dateStr}, '%') " +
            "AND deleted = 0")
    Integer getMaxSeqByDate(@Param("dateStr") String dateStr);
}
