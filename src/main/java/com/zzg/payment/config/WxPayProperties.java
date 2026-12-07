package com.zzg.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wxpay")
public record WxPayProperties(
        String mchId,
        String mchSerialNo,
        String privateKeyPath,
        String apiV3Key,
        String appid,
        String domain,
        String notifyDomain,
        String partnerKey) {
}
