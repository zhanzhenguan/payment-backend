package com.zzg.payment.controller;

import com.zzg.payment.common.api.ApiResponse;
import com.zzg.payment.common.util.HttpUtils;
import com.zzg.payment.config.WxPayProperties;
import com.zzg.payment.domain.dto.PayOrderResult;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.service.OrderInfoService;
import com.zzg.payment.service.PaymentInfoService;
import com.zzg.payment.service.WxPayService;
import com.github.wxpay.sdk.WXPayUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信支付 APIv2：保留原有统一下单与 XML 回调逻辑。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wx-pay-v2")
@Tag(name = "微信支付 APIv2")
public class WxPayV2Controller {

    private final WxPayService wxPayService;
    private final WxPayProperties wxPayProperties;
    private final OrderInfoService orderInfoService;
    private final PaymentInfoService paymentInfoService;

    @Operation(summary = "APIv2 Native 下单")
    @PostMapping("/native/{productId}")
    public ApiResponse<PayOrderResult> createNative(@PathVariable Long productId,
                                                    HttpServletRequest request) {
        return ApiResponse.ok(wxPayService.nativePayV2(productId, request.getRemoteAddr()));
    }

    /**
     * APIv2 支付通知：XML 报文、MD5/HMAC 验签、金额校验。
     */
    @Operation(summary = "APIv2 支付通知")
    @PostMapping("/native/notify")
    public String wxNotify(HttpServletRequest request) throws Exception {
        Map<String, String> returnMap = new HashMap<>();

        String body = HttpUtils.readData(request);

        // 验签
        if (!WXPayUtil.isSignatureValid(body, wxPayProperties.partnerKey())) {
            log.error("微信 v2 通知验签失败");
            returnMap.put("return_code", "FAIL");
            returnMap.put("return_msg", "验签失败");
            return WXPayUtil.mapToXml(returnMap);
        }

        Map<String, String> notifyMap = WXPayUtil.xmlToMap(body);
        if (!"SUCCESS".equals(notifyMap.get("return_code"))
                || !"SUCCESS".equals(notifyMap.get("result_code"))) {
            log.error("微信 v2 通知失败 result={}", body);
            returnMap.put("return_code", "FAIL");
            returnMap.put("return_msg", "失败");
            return WXPayUtil.mapToXml(returnMap);
        }

        String orderNo = notifyMap.get("out_trade_no");
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);

        // 校验通知金额与本地订单金额是否一致
        if (orderInfo != null
                && !orderInfo.getTotalFee().equals(Integer.valueOf(notifyMap.get("total_fee")))) {
            log.error("微信 v2 通知金额校验失败 orderNo={}", orderNo);
            returnMap.put("return_code", "FAIL");
            returnMap.put("return_msg", "金额校验失败");
            return WXPayUtil.mapToXml(returnMap);
        }

        // 幂等：状态更新和支付日志在同一事务内完成
        if (orderInfo == null) {
            log.error("微信 v2 通知订单不存在 orderNo={}", orderNo);
        } else if (!paymentInfoService.completeWxV2Payment(orderNo, notifyMap, body)) {
            OrderInfo latest = orderInfoService.getOrderByOrderNo(orderNo);
            log.info("微信 v2 通知已处理或状态已变化 orderNo={}, status={}",
                    orderNo, latest == null ? null : latest.getOrderStatus());
        }

        returnMap.put("return_code", "SUCCESS");
        returnMap.put("return_msg", "OK");
        log.info("微信 v2 支付成功，已应答 orderNo={}", orderNo);
        return WXPayUtil.mapToXml(returnMap);
    }
}
