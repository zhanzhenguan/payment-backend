package com.zzg.payment.service;

import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.domain.entity.PaymentInfo;
import com.zzg.payment.mapper.PaymentInfoMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentInfoService extends ServiceImpl<PaymentInfoMapper, PaymentInfo> {

    private final ObjectMapper objectMapper;

    private final OrderInfoService orderInfoService;

    /**
     * 支付状态更新和支付日志写入放在同一事务，避免“订单已支付但没有支付记录”。
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean completeWxPayment(String orderNo, Transaction transaction) {
        if (!orderInfoService.markPaid(orderNo, PayType.WXPAY)) {
            return false;
        }
        saveWxPaymentInfo(transaction);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean completeWxV2Payment(String orderNo, Map<String, String> notifyMap, String content) {
        if (!orderInfoService.markPaid(orderNo, PayType.WXPAY)) {
            return false;
        }
        saveWxV2PaymentInfo(notifyMap, content);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean completeAliPayment(String orderNo, Map<String, String> params) {
        if (!orderInfoService.markPaid(orderNo, PayType.ALIPAY)) {
            return false;
        }
        saveAliPaymentInfo(params);
        return true;
    }

    private void saveWxPaymentInfo(Transaction transaction) {
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.setOrderNo(transaction.getOutTradeNo());
        paymentInfo.setTransactionId(transaction.getTransactionId());
        paymentInfo.setPaymentType(PayType.WXPAY.getType());
        paymentInfo.setTradeType(transaction.getTradeType() == null
                ? null : transaction.getTradeType().name());
        paymentInfo.setTradeState(transaction.getTradeState() == null
                ? null : transaction.getTradeState().name());
        paymentInfo.setPayerTotal(transaction.getAmount() == null
                ? null : transaction.getAmount().getPayerTotal());
        paymentInfo.setContent(toJson(transaction));
        save(paymentInfo);
    }

    private void saveWxV2PaymentInfo(Map<String, String> notifyMap, String content) {
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.setOrderNo(notifyMap.get("out_trade_no"));
        paymentInfo.setTransactionId(notifyMap.get("transaction_id"));
        paymentInfo.setPaymentType(PayType.WXPAY.getType());
        paymentInfo.setTradeType(notifyMap.get("trade_type"));
        paymentInfo.setTradeState(notifyMap.get("result_code"));
        paymentInfo.setPayerTotal(parseFen(notifyMap.get("total_fee")));
        paymentInfo.setContent(content);
        save(paymentInfo);
    }

    private void saveAliPaymentInfo(Map<String, String> params) {
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.setOrderNo(params.get("out_trade_no"));
        paymentInfo.setTransactionId(params.get("trade_no"));
        paymentInfo.setPaymentType(PayType.ALIPAY.getType());
        paymentInfo.setTradeType("电脑网站支付");
        paymentInfo.setTradeState(params.get("trade_status"));
        paymentInfo.setPayerTotal(parseYuanToFen(params.get("total_amount")));
        paymentInfo.setContent(toJson(params));
        save(paymentInfo);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("序列化支付记录失败", e);
        }
    }

    private Integer parseFen(String fen) {
        if (fen == null) {
            return null;
        }
        try {
            return Integer.valueOf(fen);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseYuanToFen(String yuan) {
        if (yuan == null) {
            return null;
        }
        try {
            return new BigDecimal(yuan).movePointRight(2).intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            return null;
        }
    }
}
