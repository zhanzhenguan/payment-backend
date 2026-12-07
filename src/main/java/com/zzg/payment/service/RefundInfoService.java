package com.zzg.payment.service;

import com.zzg.payment.common.enums.AliPayTradeState;
import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.common.exception.BizException;
import com.zzg.payment.common.util.OrderNoGenerator;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.domain.entity.RefundInfo;
import com.zzg.payment.mapper.RefundInfoMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wechat.pay.java.service.refund.model.Refund;
import com.wechat.pay.java.service.refund.model.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundInfoService extends ServiceImpl<RefundInfoMapper, RefundInfo> {

    private static final int TASK_BATCH_SIZE = 100;

    private final OrderInfoService orderInfoService;

    private final ObjectMapper objectMapper;

    /**
     * 发起退款：状态流转、退款单创建在同一事务内完成。
     * 之后再去调用第三方退款接口，避免长事务占用数据库连接。
     */
    @Transactional(rollbackFor = Exception.class)
    public RefundInfo startRefund(String orderNo, String reason, PayType payType, String initialStatus) {
        OrderInfo orderInfo = orderInfoService.getOrderByOrderNo(orderNo);
        if (orderInfo == null) {
            throw new BizException(404, "订单不存在: " + orderNo);
        }
        if (hasActiveRefund(orderNo)) {
            throw new BizException("该订单已有处理中或已成功的退款");
        }
        if (!orderInfoService.markRefundProcessing(orderNo, payType)) {
            throw new BizException("当前订单状态不可退款: " + orderInfo.getOrderStatus());
        }

        RefundInfo refundInfo = new RefundInfo();
        refundInfo.setOrderNo(orderNo);
        refundInfo.setRefundNo(OrderNoGenerator.refundNo());
        refundInfo.setTotalFee(orderInfo.getTotalFee());
        refundInfo.setRefund(orderInfo.getTotalFee());
        refundInfo.setReason(reason);
        refundInfo.setRefundStatus(initialStatus);
        save(refundInfo);
        return refundInfo;
    }

    public boolean hasActiveRefund(String orderNo) {
        return lambdaQuery()
                .eq(RefundInfo::getOrderNo, orderNo)
                .in(RefundInfo::getRefundStatus,
                        Status.PROCESSING.name(),
                        Status.SUCCESS.name(),
                        AliPayTradeState.REFUND_PROCESSING.getType(),
                        AliPayTradeState.REFUND_SUCCESS.getType())
                .count() > 0;
    }

    /**
     * 微信退款申请返回后回写订单和退款单。
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyWxRefundResult(String orderNo, String refundNo, Refund refund) {
        applyWxOrderStatus(orderNo, refund.getStatus());
        updateWxRefundReturn(refundNo, refund);
    }

    /**
     * 定时任务查询退款结果后回写。
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyWxRefundQuery(Refund refund) {
        applyWxOrderStatus(refund.getOutTradeNo(), refund.getStatus());
        updateWxRefundReturn(refund.getOutRefundNo(), refund);
    }

    /**
     * 微信退款通知回写。
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyWxRefundNotify(Refund refund) {
        applyWxOrderStatus(refund.getOutTradeNo(), refund.getStatus());
        updateWxRefundNotify(refund.getOutRefundNo(), refund);
    }

    /**
     * 支付宝退款是同步返回，直接按结果回写。
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyAliRefundResult(String orderNo, String refundNo, boolean success, String content) {
        if (success) {
            orderInfoService.markRefundSuccess(orderNo, PayType.ALIPAY);
        } else {
            orderInfoService.markRefundAbnormal(orderNo, PayType.ALIPAY);
        }
        lambdaUpdate()
                .eq(RefundInfo::getRefundNo, refundNo)
                .in(RefundInfo::getRefundStatus,
                        AliPayTradeState.REFUND_PROCESSING.getType(),
                        AliPayTradeState.REFUND_ERROR.getType())
                .set(RefundInfo::getRefundStatus, success
                        ? AliPayTradeState.REFUND_SUCCESS.getType()
                        : AliPayTradeState.REFUND_ERROR.getType())
                .set(RefundInfo::getContentReturn, content)
                .set(RefundInfo::getUpdateTime, LocalDateTime.now())
                .update();
    }

    private void applyWxOrderStatus(String orderNo, Status status) {
        if (status == Status.SUCCESS) {
            orderInfoService.markRefundSuccess(orderNo, PayType.WXPAY);
        } else if (status == Status.ABNORMAL || status == Status.CLOSED) {
            orderInfoService.markRefundAbnormal(orderNo, PayType.WXPAY);
        }
    }

    private void updateWxRefundReturn(String refundNo, Refund refund) {
        var update = lambdaUpdate()
                .eq(RefundInfo::getRefundNo, refundNo)
                .set(RefundInfo::getContentReturn, toJson(refund))
                .set(RefundInfo::getUpdateTime, LocalDateTime.now());
        if (refund.getRefundId() != null) {
            update.set(RefundInfo::getRefundId, refund.getRefundId());
        }
        update.update();

        if (refund.getStatus() != null) {
            lambdaUpdate()
                    .eq(RefundInfo::getRefundNo, refundNo)
                    .eq(RefundInfo::getRefundStatus, Status.PROCESSING.name())
                    .set(RefundInfo::getRefundStatus, refund.getStatus().name())
                    .set(RefundInfo::getUpdateTime, LocalDateTime.now())
                    .update();
        }
    }

    private void updateWxRefundNotify(String refundNo, Refund refund) {
        lambdaUpdate()
                .eq(RefundInfo::getRefundNo, refundNo)
                .set(RefundInfo::getContentNotify, toJson(refund))
                .set(RefundInfo::getUpdateTime, LocalDateTime.now())
                .update();

        if (refund.getStatus() != null) {
            lambdaUpdate()
                    .eq(RefundInfo::getRefundNo, refundNo)
                    .eq(RefundInfo::getRefundStatus, Status.PROCESSING.name())
                    .set(RefundInfo::getRefundStatus, refund.getStatus().name())
                    .set(RefundInfo::getUpdateTime, LocalDateTime.now())
                    .update();
        }
    }

    public List<RefundInfo> getProcessingRefundByDuration(int minutes) {
        return lambdaQuery()
                .eq(RefundInfo::getRefundStatus, Status.PROCESSING.name())
                .le(RefundInfo::getCreateTime, LocalDateTime.now().minusMinutes(minutes))
                .last("limit " + TASK_BATCH_SIZE)
                .list();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("序列化退款记录失败", e);
        }
    }
}
