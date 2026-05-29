package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.vo.PaymentOrderVO;

/**
 * 管理员订单管理服务接口
 */
public interface AdminPaymentOrderService {

    /**
     * 分页查询订单列表
     *
     * @param page 页码
     * @param size 每页大小
     * @param orderNo 订单编号（可选）
     * @param username 用户名（可选）
     * @param orderType 订单类型（可选）
     * @param paymentStatus 支付状态（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 订单分页数据
     */
    Page<PaymentOrderVO> getOrderList(Integer page, Integer size, String orderNo, String username,
                                      Integer orderType, Integer paymentStatus, String startTime, String endTime);

    /**
     * 获取订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    PaymentOrderVO getOrderDetail(Long id);

    /**
     * 关闭订单
     *
     * @param id 订单ID
     */
    void closeOrder(Long id);

    /**
     * 退款处理
     *
     * @param id 订单ID
     */
    void refundOrder(Long id);
}
