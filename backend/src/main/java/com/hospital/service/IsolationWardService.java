package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.IsolationWardDTO;
import com.hospital.vo.IsolationWardVO;

import java.util.List;

/**
 * 住院病房服务接口
 */
public interface IsolationWardService {

    /**
     * 创建病房
     */
    void createWard(IsolationWardDTO dto);

    /**
     * 更新病房
     */
    void updateWard(Long id, IsolationWardDTO dto);

    /**
     * 删除病房
     */
    void deleteWard(Long id);

    /**
     * 根据ID查询病房
     */
    IsolationWardVO getWardById(Long id);

    /**
     * 分页查询病房列表
     */
    Page<IsolationWardVO> getWardPage(Integer pageNum, Integer pageSize, String keyword, Integer status, Integer wardType);

    /**
     * 获取可用病房列表
     */
    List<IsolationWardVO> getAvailableWards(Integer wardType);
}
