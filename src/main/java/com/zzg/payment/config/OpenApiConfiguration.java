package com.zzg.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI paymentOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("支付服务接口文档")
                .version("1.0.0")
                .description("微信支付 / 支付宝支付（JDK 17 + Spring Boot 3 重构版）"));
    }
}
