package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.ExaminationItemDTO;
import com.hospital.vo.ExaminationItemVO;

import java.util.List;

/**
 * 检查项目服务接口
 */
public interface ExaminationItemService {

    /**
     * 创建检查项目
     */
    void createExaminationItem(ExaminationItemDTO dto);

    /**
     * 更新检查项目
     */
    void updateExaminationItem(Long id, ExaminationItemDTO dto);

    /**
     * 删除检查项目
     */
    void deleteExaminationItem(Long id);

    /**
     * 根据ID查询检查项目
     */
    ExaminationItemVO getExaminationItemById(Long id);

    /**
     * 分页查询检查项目列表
     */
    Page<ExaminationItemVO> getExaminationItemPage(Integer pageNum, Integer pageSize, String keyword, Integer itemType, String category);

    /**
     * 查询所有启用的检查项目
     */
    List<ExaminationItemVO> getAllActiveExaminationItems();

    /**
     * 根据类型查询启用的检查项目
     */
    List<ExaminationItemVO> getActiveExaminationItemsByType(Integer itemType);
}
