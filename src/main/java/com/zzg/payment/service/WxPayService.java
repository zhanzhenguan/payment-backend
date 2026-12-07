package com.zzg.payment.service;

import com.zzg.payment.common.enums.OrderStatus;
import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.common.exception.BizException;
import com.zzg.payment.common.util.HttpClientUtils;
import com.zzg.payment.config.WxPayProperties;
import com.zzg.payment.domain.dto.PayOrderResult;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.domain.entity.RefundInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.wxpay.sdk.WXPayUtil;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.billdownload.BillDownloadService;
import com.wechat.pay.java.service.billdownload.model.GetFundFlowBillRequest;
import com.wechat.pay.java.service.billdownload.model.GetTradeBillRequest;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.CloseOrderRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import com.wechat.pay.java.service.payments.nativepay.model.QueryOrderByOutTradeNoRequest;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import com.wechat.pay.java.service.refund.model.QueryByOutRefundNoRequest;
import com.wechat.pay.java.service.refund.model.Refund;
import com.wechat.pay.java.service.refund.model.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WxPayService {

    /**
     * 微信 SDK 客户端懒加载：商户证书过期或网络异常时不阻断应用启动，
     * 只有真正调用微信接口时才初始化并抛出异常。
     */
    private final ObjectProvider<NativePayService> wxNativePayServiceProvider;

    private final ObjectProvider<RefundService> wxRefundServiceProvider;

    private final ObjectProvider<NotificationParser> wxNotificationParserProvider;

    private final ObjectProvider<BillDownloadService> wxBillDownloadServiceProvider;

    private final WxPayProperties wxPayProperties;

    private final HttpClient httpClient;

    private final OrderInfoService orderInfoService;

    private final RefundInfoService refundInfoService;

    private final PaymentInfoService paymentInfoService;

    private final ObjectMapper objectMapper;

    public PayOrderResult nativePay(Long productId) {
        OrderInfo orderInfo = orderInfoService.createOrderByProductId(productId, PayType.WXPAY);
        if (StringUtils.hasText(orderInfo.getCodeUrl())) {
            return new PayOrderResult(orderInfo.getCodeUrl(), orderInfo.getOrderNo());
        }

        Amount amount = new Amount();
        amount.setTotal(orderInfo.getTotalFee());

        PrepayRequest request = new PrepayRequest();
        request.setAppid(wxPayProperties.appid());
        request.setMchid(wxPayProperties.mchId());
        request.setDescription(orderInfo.getTitle());
        request.setNotifyUrl(notifyUrl());
        request.setOutTradeNo(orderInfo.getOrderNo());
        request.setAmount(amount);

        PrepayResponse response = wxNativePayService().prepay(request);
        String codeUrl = response.getCodeUrl();
        orderInfoService.saveCodeUrl(orderInfo.getOrderNo(), codeUrl);
        return new PayOrderResult(codeUrl, orderInfo.getOrderNo());
    }

    /**
     * 微信 APIv2 统一下单。
     */
    public PayOrderResult nativePayV2(Long productId) {
        return nativePayV2(productId, "127.0.0.1");
    }

    public PayOrderResult nativePayV2(Long productId, String ip) {
        OrderInfo orderInfo = orderInfoService.createOrderByProductId(productId, PayType.WXPAY);
        if (StringUtils.hasText(orderInfo.getCodeUrl())) {
            return new PayOrderResult(orderInfo.getCodeUrl(), orderInfo.getOrderNo());
        }

        Map<String, String> requestMap = new HashMap<>();
        requestMap.put("appid", wxPayProperties.appid());
        requestMap.put("mch_id", wxPayProperties.mchId());
        requestMap.put("nonce_str", WXPayUtil.generateNonceStr());
        requestMap.put("body", orderInfo.getTitle());
        requestMap.put("out_trade_no", orderInfo.getOrderNo());
        requestMap.put("total_fee", orderInfo.getTotalFee().toString());
        requestMap.put("spbill_create_ip", StringUtils.hasText(ip) ? ip : "127.0.0.1");
        requestMap.put("notify_url", notifyUrl());
        requestMap.put("trade_type", "NATIVE");

        try {
            Map<String, String> resultMap = WXPayUtil.xmlToMap(postV2("/pay/unifiedorder", requestMap));
            if ("FAIL".equals(resultMap.get("return_code"))) {
                throw new BizException("微信统一下单失败: " + resultMap.get("return_msg"));
            }
            if ("FAIL".equals(resultMap.get("result_code"))) {
                throw new BizException("微信统一下单失败: " + resultMap.get("err_code_des"));
            }
            String codeUrl = resultMap.get("code_url");
            orderInfoService.saveCodeUrl(orderInfo.getOrderNo(), codeUrl);
            return new PayOrderResult(codeUrl, orderInfo.getOrderNo());
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信 v2 统一下单异常 orderNo={}", orderInfo.getOrderNo(), e);
            throw new BizException("微信统一下单失败: " + e.getMessage());
        }
    }

    public Transaction queryOrder(String orderNo) {
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setMchid(wxPayProperties.mchId());
        request.setOutTradeNo(orderNo);
        return wxNativePayService().queryOrderByOutTradeNo(request);
    }

    public void handlePaymentNotify(String serial, String timestamp, String nonce,
                                    String signature, String body) {
        RequestParam requestParam = buildRequestParam(serial, timestamp, nonce, signature, body);
        Transaction transaction = wxNotificationParser().parse(requestParam, Transaction.class);
        if (transaction.getTradeState() != Transaction.TradeStateEnum.SUCCESS) {
            log.warn("微信支付通知状态非 SUCCESS orderNo={}, state={}",
                    transaction.getOutTradeNo(), transaction.getTradeState());
            return;
        }

        String orderNo = transaction.getOutTradeNo();
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new BizException(404, "订单不存在: " + orderNo);
        }

        Integer paidTotal = transaction.getAmount() == null ? null : transaction.getAmount().getTotal();
        if (paidTotal == null || orderInfo.getTotalFee() == null
                || !orderInfo.getTotalFee().equals(paidTotal)) {
            throw new BizException("支付金额与订单金额不一致: " + orderNo);
        }

        if (paymentInfoService.completeWxPayment(orderNo, transaction)) {
            log.info("微信支付成功 orderNo={}", orderNo);
        } else {
            logPaymentNotApplied(orderNo);
        }
    }

    public void handleRefundNotify(String serial, String timestamp, String nonce,
                                   String signature, String body) {
        RequestParam requestParam = buildRequestParam(serial, timestamp, nonce, signature, body);
        Refund refund = wxNotificationParser().parse(requestParam, Refund.class);
        refundInfoService.applyWxRefundNotify(refund);
        log.info("处理微信退款通知 orderNo={}, refundNo={}, status={}",
                refund.getOutTradeNo(), refund.getOutRefundNo(), refund.getStatus());
    }

    public void cancelOrder(String orderNo) {
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new BizException(404, "订单不存在: " + orderNo);
        }
        if (!OrderStatus.NOTPAY.getType().equals(orderInfo.getOrderStatus())) {
            throw new BizException("当前订单状态不可取消: " + orderInfo.getOrderStatus());
        }

        closeOrder(orderNo);
        if (!orderInfoService.cancelIfUnpaid(orderNo, PayType.WXPAY)) {
            throw new BizException("取消失败，订单状态已变化");
        }
    }

    public void refund(String orderNo, String reason) {
        RefundInfo refundInfo = refundInfoService.startRefund(
                orderNo, reason, PayType.WXPAY, Status.PROCESSING.name());

        CreateRequest request = new CreateRequest();
        request.setOutTradeNo(orderNo);
        request.setOutRefundNo(refundInfo.getRefundNo());
        request.setReason(reason);
        request.setNotifyUrl(notifyUrl());

        AmountReq amountReq = new AmountReq();
        amountReq.setRefund(refundInfo.getRefund().longValue());
        amountReq.setTotal(refundInfo.getTotalFee().longValue());
        amountReq.setCurrency("CNY");
        request.setAmount(amountReq);

        try {
            Refund refund = wxRefundService().create(request);
            refundInfoService.applyWxRefundResult(orderNo, refundInfo.getRefundNo(), refund);
        } catch (RuntimeException e) {
            log.error("微信退款调用失败，退款单保持处理中，等待定时任务核对 orderNo={}, refundNo={}",
                    orderNo, refundInfo.getRefundNo(), e);
            throw new BizException("微信退款失败: " + e.getMessage());
        }
    }

    public String queryRefund(String refundNo) {
        Refund refund = queryRefundEntity(refundNo);
        return toJson(refund);
    }

    public void checkOrderStatus(String orderNo) {
        Transaction transaction = queryOrder(orderNo);
        if (transaction.getTradeState() == Transaction.TradeStateEnum.SUCCESS) {
            if (!paymentInfoService.completeWxPayment(orderNo, transaction)) {
                log.info("核对订单：订单已处理 orderNo={}", orderNo);
            }
        } else if (transaction.getTradeState() == Transaction.TradeStateEnum.NOTPAY) {
            closeOrder(orderNo);
            orderInfoService.closeIfUnpaid(orderNo, PayType.WXPAY);
        }
    }

    public void checkRefundStatus(String refundNo) {
        Refund refund = queryRefundEntity(refundNo);
        refundInfoService.applyWxRefundQuery(refund);
    }

    public String queryBill(String billDate, String type) {
        if ("tradebill".equalsIgnoreCase(type)) {
            GetTradeBillRequest request = new GetTradeBillRequest();
            request.setBillDate(billDate);
            return wxBillDownloadService().getTradeBill(request).getDownloadUrl();
        }
        GetFundFlowBillRequest request = new GetFundFlowBillRequest();
        request.setBillDate(billDate);
        return wxBillDownloadService().getFundFlowBill(request).getDownloadUrl();
    }

    public String downloadBill(String billDate, String type) {
        String downloadUrl = queryBill(billDate, type);
        HttpRequest request = HttpRequest.newBuilder(URI.create(downloadUrl))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                throw new BizException("下载微信账单失败, HTTP " + response.statusCode());
            }
            return response.body();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new BizException("下载微信账单失败: " + e.getMessage());
        }
    }

    private String postV2(String path, Map<String, String> requestMap) throws Exception {
        String url = (StringUtils.hasText(wxPayProperties.domain())
                ? wxPayProperties.domain() : "https://api.mch.weixin.qq.com") + path;
        String xml = WXPayUtil.generateSignedXml(requestMap, wxPayProperties.partnerKey());
        HttpClientUtils client = new HttpClientUtils(url);
        client.setHttps(url.startsWith("https"));
        client.setXmlParam(xml);
        client.post();
        return client.getContent();
    }

    private void closeOrder(String orderNo) {
        CloseOrderRequest request = new CloseOrderRequest();
        request.setMchid(wxPayProperties.mchId());
        request.setOutTradeNo(orderNo);
        wxNativePayService().closeOrder(request);
    }

    private Refund queryRefundEntity(String refundNo) {
        QueryByOutRefundNoRequest request = new QueryByOutRefundNoRequest();
        request.setOutRefundNo(refundNo);
        return wxRefundService().queryByOutRefundNo(request);
    }

    private NativePayService wxNativePayService() {
        return wxClient(wxNativePayServiceProvider, "NativePayService");
    }

    private RefundService wxRefundService() {
        return wxClient(wxRefundServiceProvider, "RefundService");
    }

    private NotificationParser wxNotificationParser() {
        return wxClient(wxNotificationParserProvider, "NotificationParser");
    }

    private BillDownloadService wxBillDownloadService() {
        return wxClient(wxBillDownloadServiceProvider, "BillDownloadService");
    }

    /**
     * 取微信 SDK 客户端。SDK 初始化会下载平台证书，
     * 商户证书过期或网络不可达时转成业务异常，避免抛出难以理解的 Bean 创建异常。
     */
    private <T> T wxClient(ObjectProvider<T> provider, String clientName) {
        try {
            return provider.getObject();
        } catch (BeansException e) {
            throw new BizException("微信支付客户端初始化失败（" + clientName
                    + "），请检查商户证书是否过期、商户号与证书序列号是否匹配");
        }
    }

    private RequestParam buildRequestParam(String serial, String timestamp, String nonce,
                                           String signature, String body) {
        return new RequestParam.Builder()
                .serialNumber(serial)
                .timestamp(timestamp)
                .nonce(nonce)
                .signature(signature)
                .body(body)
                .build();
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

    private String notifyUrl() {
        String notifyDomain = wxPayProperties.notifyDomain();
        if (notifyDomain.endsWith("/")) {
            notifyDomain = notifyDomain.substring(0, notifyDomain.length() - 1);
        }
        return notifyDomain + "/api/wx-pay/native/notify";
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("序列化微信数据失败", e);
        }
    }
}
