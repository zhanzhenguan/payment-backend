package com.zzg.payment.config;

import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.service.billdownload.BillDownloadService;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.refund.RefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.Assert;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * 微信支付 APIv3 客户端装配。
 * 使用官方 SDK：签名、验签、平台证书自动更新都由 SDK 完成。
 */
@Configuration
@RequiredArgsConstructor
public class WxPayConfiguration {

    private final WxPayProperties properties;

    /**
     * 账单下载使用的 JDK HttpClient。
     */
    @Bean
    public HttpClient httpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 官方 SDK 在 build() 时会同步下载平台证书。
     * 标记为懒加载，避免商户证书过期/网络异常时阻断整个应用启动，
     * 失败只在真正调用微信接口时暴露。
     */
    @Lazy
    @Bean
    public RSAAutoCertificateConfig wxPaySdkConfig() {
        Assert.hasText(properties.mchId(), "wxpay.mch-id 未配置");
        Assert.hasText(properties.mchSerialNo(), "wxpay.mch-serial-no 未配置");
        Assert.hasText(properties.privateKeyPath(), "wxpay.private-key-path 未配置");
        Assert.hasText(properties.apiV3Key(), "wxpay.api-v3-key 未配置");

        return new RSAAutoCertificateConfig.Builder()
                .merchantId(properties.mchId())
                .privateKeyFromPath(properties.privateKeyPath())
                .merchantSerialNumber(properties.mchSerialNo())
                .apiV3Key(properties.apiV3Key())
                .build();
    }

    @Lazy
    @Bean
    public NativePayService wxNativePayService(RSAAutoCertificateConfig config) {
        return new NativePayService.Builder().config(config).build();
    }

    @Lazy
    @Bean
    public RefundService wxRefundService(RSAAutoCertificateConfig config) {
        return new RefundService.Builder().config(config).build();
    }

    @Lazy
    @Bean
    public BillDownloadService wxBillDownloadService(RSAAutoCertificateConfig config) {
        return new BillDownloadService.Builder().config(config).build();
    }

    @Lazy
    @Bean
    public NotificationParser wxNotificationParser(RSAAutoCertificateConfig config) {
        return new NotificationParser(config);
    }
}
