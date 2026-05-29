package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.PaymentDTO;
import com.hospital.service.PaymentService;
import com.hospital.vo.PaymentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * 测试支付宝配置
     */
    @GetMapping("/test/alipay-config")
    public Result<Map<String, Object>> testAlipayConfig() {
        Map<String, Object> config = paymentService.getAlipayConfig();
        return Result.success("支付宝配置信息", config);
    }

    /**
     * 创建支付订单
     */
    @OperationLog("创建支付订单")
    @PostMapping("/create")
    public Result<PaymentVO> createPayment(@Validated @RequestBody PaymentDTO paymentDTO) {
        log.info("创建支付订单：{}", paymentDTO);
        PaymentVO vo = paymentService.createPayment(paymentDTO);
        return Result.success("创建支付订单成功", vo);
    }

    /**
     * 支付宝异步回调
     */
    @PostMapping("/callback/alipay")
    public String alipayCallback(HttpServletRequest request) {
        log.info("收到支付宝异步回调");
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        return paymentService.handleAlipayCallback(params);
    }

    /**
     * 支付宝同步回调
     */
    @GetMapping("/return/alipay")
    public Result<PaymentVO> alipayReturn(HttpServletRequest request) {
        log.info("收到支付宝同步回调");
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        PaymentVO vo = paymentService.handleAlipayReturn(params);
        return Result.success("支付结果查询成功", vo);
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status")
    public Result<PaymentVO> queryPaymentStatus(
            @RequestParam String orderNo,
            @RequestParam Integer orderType) {
        log.info("查询支付状态：orderNo={}, orderType={}", orderNo, orderType);
        PaymentVO vo = paymentService.queryPaymentStatus(orderNo, orderType);
        return Result.success(vo);
    }

    /**
     * 模拟支付（用于测试和微信支付）
     */
    @OperationLog("模拟支付")
    @PostMapping("/mock")
    public Result<PaymentVO> mockPayment(
            @RequestParam String orderNo,
            @RequestParam Integer orderType) {
        log.info("模拟支付：orderNo={}, orderType={}", orderNo, orderType);
        PaymentVO vo = paymentService.mockPayment(orderNo, orderType);
        return Result.success("支付成功", vo);
    }

    /**
     * 手动同步支付宝订单状态（用于沙箱环境异步回调不可用的情况）
     */
    @OperationLog("同步支付宝订单状态")
    @PostMapping("/sync/alipay")
    public Result<PaymentVO> syncAlipayOrder(@RequestParam String outTradeNo) {
        log.info("手动同步支付宝订单状态：outTradeNo={}", outTradeNo);
        PaymentVO vo = paymentService.syncAlipayOrderStatus(outTradeNo);
        return Result.success("订单状态同步成功", vo);
    }
}
