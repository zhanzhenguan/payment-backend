package com.zzg.payment.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.AlipayConstants;
import com.alipay.api.DefaultAlipayClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlipayConfiguration {

    @Bean
    public AlipayClient alipayClient(AlipayProperties properties) throws AlipayApiException {
        AlipayConfig config = new AlipayConfig();
        config.setServerUrl(properties.gatewayUrl());
        config.setAppId(properties.appId());
        config.setPrivateKey(properties.merchantPrivateKey());
        config.setFormat(AlipayConstants.FORMAT_JSON);
        config.setCharset(AlipayConstants.CHARSET_UTF8);
        config.setAlipayPublicKey(properties.alipayPublicKey());
        config.setSignType(AlipayConstants.SIGN_TYPE_RSA2);
        return new DefaultAlipayClient(config);
    }
}
