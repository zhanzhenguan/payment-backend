package com.zzg.payment.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConstants;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayDataDataserviceBillDownloadurlQueryRequest;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.request.AlipayTradeFastpayRefundQueryRequest;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayDataDataserviceBillDownloadurlQueryResponse;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.zzg.payment.common.enums.AliPayTradeState;
import com.zzg.payment.common.enums.OrderStatus;
import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.common.exception.BizException;
import com.zzg.payment.config.AlipayProperties;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.domain.entity.RefundInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class AliPayService {

    private final AlipayClient alipayClient;
    private final AlipayProperties properties;
    private final OrderInfoService orderInfoService;
    private final PaymentInfoService paymentInfoService;
    private final RefundInfoService refundInfoService;
    private final ObjectMapper objectMapper;

    /**
     * 统一收单下单，返回可直接提交的支付表单 HTML。
     */
    public String tradeCreate(Long productId) {
        OrderInfo orderInfo = orderInfoService.createOrderByProductId(productId, PayType.ALIPAY);

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(properties.notifyUrl());
        request.setReturnUrl(properties.returnUrl());

        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderInfo.getOrderNo());
        bizContent.put("total_amount", BigDecimal.valueOf(orderInfo.getTotalFee()).movePointLeft(2));
        bizContent.put("subject", orderInfo.getTitle());
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        request.setBizContent(toJson(bizContent));

        try {
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            if (!response.isSuccess()) {
                log.error("支付宝下单失败 code={}, msg={}", response.getCode(), response.getSubMsg());
                throw new BizException("创建支付交易失败");
            }
            return response.getBody();
        } catch (AlipayApiException e) {
            log.error("支付宝下单异常", e);
            throw new BizException("创建支付交易失败: " + e.getMessage());
        }
    }

    /**
     * 支付通知处理，返回值对应支付宝要求的 success / failure。
     */
    public boolean handleNotify(Map<String, String> params) {
        if (!verifySignature(params)) {
            return false;
        }

        String orderNo = params.get("out_trade_no");
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);
        if (orderInfo == null) {
            log.error("支付宝通知对应订单不存在 orderNo={}", orderNo);
            return false;
        }
        if (!amountMatches(orderInfo, params.get("total_amount"))) {
            log.error("支付宝通知金额校验失败 orderNo={}, totalAmount={}", orderNo, params.get("total_amount"));
            return false;
        }
        if (!Objects.equals(properties.sellerId(), params.get("seller_id"))) {
            log.error("支付宝通知商家 pid 校验失败 orderNo={}", orderNo);
            return false;
        }
        if (!Objects.equals(properties.appId(), params.get("app_id"))) {
            log.error("支付宝通知 appId 校验失败 orderNo={}", orderNo);
            return false;
        }
        if (!AliPayTradeState.SUCCESS.getType().equals(params.get("trade_status"))) {
            log.warn("支付宝通知交易未成功 orderNo={}, tradeStatus={}",
                    orderNo, params.get("trade_status"));
            // 已验签但交易未成功，无需支付宝重试
            return true;
        }

        if (paymentInfoService.completeAliPayment(orderNo, params)) {
            log.info("支付宝支付成功 orderNo={}", orderNo);
        } else {
            logPaymentNotApplied(orderNo);
        }
        return true;
    }

    public void cancelOrder(String orderNo) {
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new BizException(404, "订单不存在: " + orderNo);
        }
        if (!OrderStatus.NOTPAY.getType().equals(orderInfo.getOrderStatus())) {
            throw new BizException("当前订单状态不可取消: " + orderInfo.getOrderStatus());
        }

        if (!closeOrder(orderNo)) {
            throw new BizException("支付宝关单失败，订单可能已支付");
        }
        if (!orderInfoService.cancelIfUnpaid(orderNo, PayType.ALIPAY)) {
            throw new BizException("取消失败，订单状态已变化");
        }
    }

    public String queryOrder(String orderNo) {
        AlipayTradeQueryResponse response = queryOrderResponse(orderNo);
        return response == null ? null : response.getBody();
    }

    /**
     * 主动查单核对状态：未创建/未支付则关单，已支付则补记支付信息。
     */
    public void checkOrderStatus(String orderNo) {
        AlipayTradeQueryResponse response = queryOrderResponse(orderNo);
        if (response == null || !response.isSuccess()) {
            log.warn("支付宝订单未创建 orderNo={}", orderNo);
            orderInfoService.closeIfUnpaid(orderNo, PayType.ALIPAY);
            return;
        }

        String tradeStatus = response.getTradeStatus();
        if (AliPayTradeState.NOTPAY.getType().equals(tradeStatus)) {
            if (closeOrder(orderNo)) {
                orderInfoService.closeIfUnpaid(orderNo, PayType.ALIPAY);
            }
        } else if (AliPayTradeState.SUCCESS.getType().equals(tradeStatus)) {
            if (!paymentInfoService.completeAliPayment(orderNo, toPaymentParams(response))) {
                log.info("支付宝订单已处理 orderNo={}", orderNo);
            }
        }
    }

    public void refund(String orderNo, String reason) {
        RefundInfo refundInfo = refundInfoService.startRefund(
                orderNo, reason, PayType.ALIPAY, AliPayTradeState.REFUND_PROCESSING.getType());

        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderNo);
        bizContent.put("refund_amount", BigDecimal.valueOf(refundInfo.getRefund()).movePointLeft(2));
        bizContent.put("refund_reason", reason);
        request.setBizContent(toJson(bizContent));

        try {
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            refundInfoService.applyAliRefundResult(orderNo, refundInfo.getRefundNo(),
                    response.isSuccess(), response.getBody());
            if (!response.isSuccess()) {
                log.error("支付宝退款失败 code={}, msg={}", response.getCode(), response.getSubMsg());
            }
        } catch (AlipayApiException e) {
            log.error("支付宝退款异常 orderNo={}", orderNo, e);
            refundInfoService.applyAliRefundResult(orderNo, refundInfo.getRefundNo(), false, null);
            throw new BizException("创建退款申请失败: " + e.getMessage());
        }
    }

    public String queryRefund(String orderNo) {
        AlipayTradeFastpayRefundQueryRequest request = new AlipayTradeFastpayRefundQueryRequest();
        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderNo);
        bizContent.put("out_request_no", orderNo);
        request.setBizContent(toJson(bizContent));
        try {
            var response = alipayClient.execute(request);
            return response.isSuccess() ? response.getBody() : null;
        } catch (AlipayApiException e) {
            throw new BizException("查询退款失败: " + e.getMessage());
        }
    }

    public String queryBill(String billDate, String type) {
        AlipayDataDataserviceBillDownloadurlQueryRequest request =
                new AlipayDataDataserviceBillDownloadurlQueryRequest();
        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("bill_type", type);
        bizContent.put("bill_date", billDate);
        request.setBizContent(toJson(bizContent));
        try {
            AlipayDataDataserviceBillDownloadurlQueryResponse response = alipayClient.execute(request);
            if (!response.isSuccess()) {
                throw new BizException("申请账单失败: " + response.getSubMsg());
            }
            return response.getBillDownloadUrl();
        } catch (AlipayApiException e) {
            throw new BizException("申请账单失败: " + e.getMessage());
        }
    }

    private boolean verifySignature(Map<String, String> params) {
        try {
            boolean verified = AlipaySignature.rsaCheckV1(params, properties.alipayPublicKey(),
                    AlipayConstants.CHARSET_UTF8, AlipayConstants.SIGN_TYPE_RSA2);
            if (!verified) {
                log.error("支付宝通知验签失败");
            }
            return verified;
        } catch (AlipayApiException e) {
            log.error("支付宝通知验签异常", e);
            return false;
        }
    }

    private boolean amountMatches(OrderInfo orderInfo, String totalAmount) {
        if (totalAmount == null) {
            return false;
        }
        try {
            int cents = new BigDecimal(totalAmount).movePointRight(2).intValueExact();
            return orderInfo.getTotalFee() == cents;
        } catch (ArithmeticException e) {
            return false;
        }
    }

    private AlipayTradeQueryResponse queryOrderResponse(String orderNo) {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderNo);
        request.setBizContent(toJson(bizContent));
        try {
            return alipayClient.execute(request);
        } catch (AlipayApiException e) {
            throw new BizException("查单接口调用失败: " + e.getMessage());
        }
    }

    private boolean closeOrder(String orderNo) {
        AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderNo);
        request.setBizContent(toJson(bizContent));
        try {
            var response = alipayClient.execute(request);
            if (!response.isSuccess()) {
                log.warn("支付宝关单未成功 orderNo={}, code={}, msg={}",
                        orderNo, response.getCode(), response.getSubMsg());
                return false;
            }
            return true;
        } catch (AlipayApiException e) {
            throw new BizException("关单接口调用失败: " + e.getMessage());
        }
    }

    private Map<String, String> toPaymentParams(AlipayTradeQueryResponse response) {
        Map<String, String> params = new HashMap<>();
        params.put("out_trade_no", response.getOutTradeNo());
        params.put("trade_no", response.getTradeNo());
        params.put("trade_status", response.getTradeStatus());
        params.put("total_amount", response.getTotalAmount());
        return params;
    }

    private void logPaymentNotApplied(String orderNo) {
        OrderInfo latest = orderInfoService.getOrderByOrderNo(orderNo);
        if (latest == null) {
            log.error("支付通知对应的订单不存在 orderNo={}", orderNo);
            return;
        }
        if (OrderStatus.CLOSED.getType().equals(latest.getOrderStatus())
                || OrderStatus.CANCEL.getType().equals(latest.getOrderStatus())) {
            log.error("迟到支付：订单已关闭/取消，需人工处理 orderNo={}, status={}",
                    orderNo, latest.getOrderStatus());
        } else {
            log.info("支付通知已处理，忽略重复通知 orderNo={}, status={}",
                    orderNo, latest.getOrderStatus());
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BizException("支付宝请求参数序列化失败");
        }
    }
}
