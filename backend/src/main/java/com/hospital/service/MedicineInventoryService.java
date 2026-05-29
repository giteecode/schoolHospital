package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.InventoryChangeDTO;
import com.hospital.dto.InventoryConfigDTO;
import com.hospital.vo.InventoryAlertVO;
import com.hospital.vo.InventoryLogVO;
import com.hospital.vo.MedicineInventoryVO;

import java.util.List;

/**
 * 药品库存服务接口
 */
public interface MedicineInventoryService {

    /**
     * 分页查询库存列表
     */
    Page<MedicineInventoryVO> getInventoryPage(Integer pageNum, Integer pageSize, String keyword, Boolean alertOnly);

    /**
     * 根据药品ID查询库存
     */
    MedicineInventoryVO getInventoryByMedicineId(Long medicineId);

    /**
     * 更新库存（入库/出库/调整）
     */
    void updateInventory(InventoryChangeDTO dto);

    /**
     * 更新库存配置（最小库存、仓库位置）
     */
    void updateInventoryConfig(InventoryConfigDTO dto);

    /**
     * 查询库存变动日志
     */
    Page<InventoryLogVO> getInventoryLogs(Long medicineId, Integer pageNum, Integer pageSize);

    /**
     * 获取库存预警列表
     */
    List<InventoryAlertVO> getInventoryAlerts();

    /**
     * 获取预警数量
     */
    Long getAlertCount();
}
