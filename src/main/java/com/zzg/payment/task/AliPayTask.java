package com.zzg.payment.task;

import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.service.AliPayService;
import com.zzg.payment.service.OrderInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AliPayTask {

    private final OrderInfoService orderInfoService;
    private final AliPayService aliPayService;

    /**
     * 定时核对超时未支付的支付宝订单。
     */
    @Scheduled(cron = "${payment.task.order-check-cron}")
    public void orderConfirm() {
        List<OrderInfo> orderInfoList =
                orderInfoService.getNoPayOrderByDuration(1, PayType.ALIPAY);
        for (OrderInfo orderInfo : orderInfoList) {
            try {
                aliPayService.checkOrderStatus(orderInfo.getOrderNo());
            } catch (Exception e) {
                log.error("核对支付宝订单状态失败 orderNo={}", orderInfo.getOrderNo(), e);
            }
        }
    }
}
