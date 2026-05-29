package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.MedicineDTO;
import com.hospital.vo.MedicineVO;

import java.util.List;

/**
 * 药品信息服务接口
 */
public interface MedicineService {

    /**
     * 创建药品
     */
    void createMedicine(MedicineDTO medicineDTO);

    /**
     * 更新药品信息
     */
    void updateMedicine(Long id, MedicineDTO medicineDTO);

    /**
     * 删除药品
     */
    void deleteMedicine(Long id);

    /**
     * 根据ID查询药品
     */
    MedicineVO getMedicineById(Long id);

    /**
     * 分页查询药品列表
     */
    Page<MedicineVO> getMedicinePage(Integer pageNum, Integer pageSize, String keyword, Integer medicineType);

    /**
     * 查询所有启用的药品
     */
    List<MedicineVO> getAllActiveMedicines();
}
