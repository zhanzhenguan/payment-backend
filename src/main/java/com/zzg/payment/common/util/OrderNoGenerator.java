package com.zzg.payment.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号/退款单号生成器（线程安全）。
 */
public final class OrderNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoGenerator() {
    }

    public static String orderNo() {
        return "ORDER_" + timestampWithRandom();
    }

    public static String refundNo() {
        return "REFUND_" + timestampWithRandom();
    }

    private static String timestampWithRandom() {
        return LocalDateTime.now().format(FORMATTER)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }
}
