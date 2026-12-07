package com.zzg.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "alipay")
public record AlipayProperties(
        String appId,
        String sellerId,
        String gatewayUrl,
        String merchantPrivateKey,
        String alipayPublicKey,
        String notifyUrl,
        String returnUrl) {
}
