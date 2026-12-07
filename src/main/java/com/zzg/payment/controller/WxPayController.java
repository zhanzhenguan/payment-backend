package com.zzg.payment.controller;

import com.zzg.payment.common.api.ApiResponse;
import com.zzg.payment.domain.dto.PayOrderResult;
import com.zzg.payment.service.WxPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wx-pay")
@Tag(name = "微信支付 APIv3")
public class WxPayController {

    private final WxPayService wxPayService;

    @Operation(summary = "Native 下单，生成支付二维码")
    @PostMapping("/native/{productId}")
    public ApiResponse<PayOrderResult> nativePay(@PathVariable Long productId) {
        return ApiResponse.ok(wxPayService.nativePay(productId));
    }

    /**
     * 支付通知：微信通过该接口推送支付结果，验签失败或处理异常时返回 500 触发重试。
     */
    @Operation(summary = "支付通知")
    @PostMapping("/native/notify")
    public ResponseEntity<Map<String, String>> nativeNotify(@RequestBody String body,
                                                            HttpServletRequest request) {
        try {
            wxPayService.handlePaymentNotify(
                    request.getHeader("Wechatpay-Serial"),
                    request.getHeader("Wechatpay-Timestamp"),
                    request.getHeader("Wechatpay-Nonce"),
                    request.getHeader("Wechatpay-Signature"),
                    body);
            return ResponseEntity.ok(Map.of("code", "SUCCESS", "message", "成功"));
        } catch (Exception e) {
            log.error("处理微信支付通知失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("code", "ERROR", "message", "失败"));
        }
    }

    @Operation(summary = "用户取消订单")
    @PostMapping("/cancel/{orderNo}")
    public ApiResponse<Void> cancel(@PathVariable String orderNo) {
        wxPayService.cancelOrder(orderNo);
        return ApiResponse.of(0, "订单已取消", null);
    }

    @Operation(summary = "查询订单")
    @GetMapping("/query/{orderNo}")
    public ApiResponse<Map<String, Object>> queryOrder(@PathVariable String orderNo) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("result", wxPayService.queryOrder(orderNo)));
    }

    @Operation(summary = "申请退款")
    @PostMapping("/refunds/{orderNo}/{reason}")
    public ApiResponse<Void> refunds(@PathVariable String orderNo, @PathVariable String reason) {
        wxPayService.refund(orderNo, reason);
        return ApiResponse.ok();
    }

    @Operation(summary = "查询退款")
    @GetMapping("/query-refund/{refundNo}")
    public ApiResponse<Map<String, Object>> queryRefund(@PathVariable String refundNo) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("result", wxPayService.queryRefund(refundNo)));
    }

    @Operation(summary = "退款结果通知")
    @PostMapping("/refunds/notify")
    public ResponseEntity<Map<String, String>> refundsNotify(@RequestBody String body,
                                                             HttpServletRequest request) {
        try {
            wxPayService.handleRefundNotify(
                    request.getHeader("Wechatpay-Serial"),
                    request.getHeader("Wechatpay-Timestamp"),
                    request.getHeader("Wechatpay-Nonce"),
                    request.getHeader("Wechatpay-Signature"),
                    body);
            return ResponseEntity.ok(Map.of("code", "SUCCESS", "message", "成功"));
        } catch (Exception e) {
            log.error("处理微信退款通知失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("code", "ERROR", "message", "失败"));
        }
    }

    @Operation(summary = "获取账单下载地址")
    @GetMapping("/querybill/{billDate}/{type}")
    public ApiResponse<Map<String, Object>> queryTradeBill(@PathVariable String billDate,
                                                           @PathVariable String type) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("downloadUrl", wxPayService.queryBill(billDate, type)));
    }

    @Operation(summary = "下载账单")
    @GetMapping("/downloadbill/{billDate}/{type}")
    public ApiResponse<Map<String, Object>> downloadBill(@PathVariable String billDate,
                                                         @PathVariable String type) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("result", wxPayService.downloadBill(billDate, type)));
    }
}
