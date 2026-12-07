package com.zzg.payment.domain.dto;

/**
 * 下单结果：支付二维码链接 + 商户订单号。
 */
public record PayOrderResult(String codeUrl, String orderNo) {
}
