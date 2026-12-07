package com.zzg.payment.task;

import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.common.exception.BizException;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.domain.entity.RefundInfo;
import com.zzg.payment.service.OrderInfoService;
import com.zzg.payment.service.RefundInfoService;
import com.zzg.payment.service.WxPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WxPayTask {

    private final OrderInfoService orderInfoService;
    private final WxPayService wxPayService;
    private final RefundInfoService refundInfoService;

    /**
     * 定时核对超时未支付订单。
     */
    @Scheduled(cron = "${payment.task.order-check-cron}")
    public void orderConfirm() {
        List<OrderInfo> orderInfoList =
                orderInfoService.getNoPayOrderByDuration(1, PayType.WXPAY);
        for (OrderInfo orderInfo : orderInfoList) {
            try {
                wxPayService.checkOrderStatus(orderInfo.getOrderNo());
            } catch (BizException e) {
                log.warn("核对微信订单状态失败 orderNo={}, reason={}",
                        orderInfo.getOrderNo(), e.getMessage());
            } catch (Exception e) {
                log.error("核对微信订单状态失败 orderNo={}", orderInfo.getOrderNo(), e);
            }
        }
    }

    /**
     * 定时核对处理中退款单。
     */
    @Scheduled(cron = "${payment.task.refund-check-cron}")
    public void refundConfirm() {
        List<RefundInfo> refundInfoList = refundInfoService.getProcessingRefundByDuration(1);
        for (RefundInfo refundInfo : refundInfoList) {
            try {
                wxPayService.checkRefundStatus(refundInfo.getRefundNo());
            } catch (BizException e) {
                log.warn("核对微信退款状态失败 refundNo={}, reason={}",
                        refundInfo.getRefundNo(), e.getMessage());
            } catch (Exception e) {
                log.error("核对微信退款状态失败 refundNo={}", refundInfo.getRefundNo(), e);
            }
        }
    }
}
