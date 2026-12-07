package com.zzg.payment.controller;

import com.zzg.payment.common.api.ApiResponse;
import com.zzg.payment.service.AliPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ali-pay")
@Tag(name = "支付宝支付")
public class AliPayController {

    private final AliPayService aliPayService;

    @Operation(summary = "统一收单下单，返回支付表单")
    @PostMapping("/trade/page/pay/{productId}")
    public ApiResponse<Map<String, Object>> tradePagePay(@PathVariable Long productId) {

        //支付宝开放平台接受 request 请求对象后
        // 会为开发者生成一个html 形式的 form表单，包含自动提交的脚本
        String formStr = aliPayService.tradeCreate(productId);
        //我们将form表单字符串返回给前端程序，之后前端将会调用自动提交脚本，进行表单的提交
        //此时，表单会自动提交到action属性所指向的支付宝开放平台中，从而为用户展示一个支付页面

        return ApiResponse.ok(Map.of("formStr", formStr));
    }

    /**
     * 支付宝异步通知：必须返回 success 才停止重试。
     */
    @Operation(summary = "支付通知")
    @PostMapping("/trade/notify")
    public String tradeNotify(@RequestParam Map<String, String> params) {
        log.info("接收到支付宝支付通知 outTradeNo={}", params.get("out_trade_no"));
        return aliPayService.handleNotify(params) ? "success" : "failure";
    }

    @Operation(summary = "用户取消订单")
    @PostMapping("/trade/close/{orderNo}")
    public ApiResponse<Void> cancel(@PathVariable String orderNo) {
        aliPayService.cancelOrder(orderNo);
        return ApiResponse.of(0, "订单已取消", null);
    }

    @Operation(summary = "查询订单")
    @GetMapping("/trade/query/{orderNo}")
    public ApiResponse<Map<String, Object>> queryOrder(@PathVariable String orderNo) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("result", aliPayService.queryOrder(orderNo)));
    }

    @Operation(summary = "申请退款")
    @PostMapping("/trade/refund/{orderNo}/{reason}")
    public ApiResponse<Void> refunds(@PathVariable String orderNo, @PathVariable String reason) {
        aliPayService.refund(orderNo, reason);
        return ApiResponse.ok();
    }

    @Operation(summary = "查询退款")
    @GetMapping("/trade/fastpay/refund/{orderNo}")
    public ApiResponse<Map<String, Object>> queryRefund(@PathVariable String orderNo) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("result", aliPayService.queryRefund(orderNo)));
    }

    @Operation(summary = "获取账单下载地址")
    @GetMapping("/bill/downloadurl/query/{billDate}/{type}")
    public ApiResponse<Map<String, Object>> queryTradeBill(@PathVariable String billDate,
                                                           @PathVariable String type) {
        return ApiResponse.ok(Collections.<String, Object>singletonMap("downloadUrl", aliPayService.queryBill(billDate, type)));
    }
}
