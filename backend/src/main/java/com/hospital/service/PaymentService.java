package com.hospital.service;

import com.hospital.dto.PaymentDTO;
import com.hospital.vo.PaymentVO;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService {

    /**
     * 创建支付订单
     * @param paymentDTO 支付信息
     * @return 支付结果（包含支付宝表单或模拟支付结果）
     */
    PaymentVO createPayment(PaymentDTO paymentDTO);

    /**
     * 支付宝异步回调处理
     * @param params 回调参数
     * @return 处理结果
     */
    String handleAlipayCallback(Map<String, String> params);

    /**
     * 支付宝同步回调处理
     * @param params 回调参数
     * @return 支付结果
     */
    PaymentVO handleAlipayReturn(Map<String, String> params);

    /**
     * 查询支付状态
     * @param orderNo 订单号
     * @param orderType 订单类型
     * @return 支付状态
     */
    PaymentVO queryPaymentStatus(String orderNo, Integer orderType);

    /**
     * 模拟支付（用于测试）
     * @param orderNo 订单号
     * @param orderType 订单类型
     * @return 支付结果
     */
    PaymentVO mockPayment(String orderNo, Integer orderType);

    /**
     * 获取支付宝配置信息（用于测试）
     * @return 配置信息
     */
    Map<String, Object> getAlipayConfig();

    /**
     * 手动同步支付宝订单状态（用于沙箱环境）
     * @param outTradeNo 商户订单号
     * @return 支付结果
     */
    PaymentVO syncAlipayOrderStatus(String outTradeNo);
}
