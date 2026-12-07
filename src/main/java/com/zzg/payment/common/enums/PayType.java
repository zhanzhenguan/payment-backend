package com.zzg.payment.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PayType {

    WXPAY("微信"),

    ALIPAY("支付宝");

    private final String type;
}
