package com.zzg.payment.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AliPayTradeState {

    SUCCESS("TRADE_SUCCESS"),

    NOTPAY("WAIT_BUYER_PAY"),

    CLOSED("TRADE_CLOSED"),

    REFUND_PROCESSING("REFUND_PROCESSING"),

    REFUND_SUCCESS("REFUND_SUCCESS"),

    REFUND_ERROR("REFUND_ERROR");

    private final String type;
}
