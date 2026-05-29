package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.service.AdminPaymentOrderService;
import com.hospital.vo.PaymentOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员订单管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/payment-orders")
public class AdminPaymentOrderController {

    @Autowired
    private AdminPaymentOrderService adminPaymentOrderService;

    /**
     * 分页查询订单列表
     */
    @GetMapping
    public Result<Page<PaymentOrderVO>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer paymentStatus,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        log.info("分页查询订单列表：page={}, size={}, orderNo={}, username={}, orderType={}, paymentStatus={}, startTime={}, endTime={}",
                page, size, orderNo, username, orderType, paymentStatus, startTime, endTime);
        Page<PaymentOrderVO> result = adminPaymentOrderService.getOrderList(
                page, size, orderNo, username, orderType, paymentStatus, startTime, endTime);
        return Result.success(result);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<PaymentOrderVO> getOrderDetail(@PathVariable Long id) {
        log.info("获取订单详情：id={}", id);
        PaymentOrderVO vo = adminPaymentOrderService.getOrderDetail(id);
        return Result.success(vo);
    }

    /**
     * 关闭订单
     */
    @OperationLog("关闭订单")
    @PutMapping("/{id}/close")
    public Result<Void> closeOrder(@PathVariable Long id) {
        log.info("关闭订单：id={}", id);
        adminPaymentOrderService.closeOrder(id);
        return Result.success("订单已关闭");
    }

    /**
     * 退款处理
     */
    @OperationLog("订单退款")
    @PutMapping("/{id}/refund")
    public Result<Void> refundOrder(@PathVariable Long id) {
        log.info("退款处理：id={}", id);
        adminPaymentOrderService.refundOrder(id);
        return Result.success("退款成功");
    }
}
