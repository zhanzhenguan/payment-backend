package com.zzg.payment.service;

import com.zzg.payment.common.enums.OrderStatus;
import com.zzg.payment.common.enums.PayType;
import com.zzg.payment.common.exception.BizException;
import com.zzg.payment.common.util.OrderNoGenerator;
import com.zzg.payment.domain.entity.OrderInfo;
import com.zzg.payment.domain.entity.Product;
import com.zzg.payment.mapper.OrderInfoMapper;
import com.zzg.payment.mapper.ProductMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderInfoService extends ServiceImpl<OrderInfoMapper, OrderInfo> {

    /**
     * 微信支付二维码有效期约 2 小时，超过后不再复用旧订单。
     */
    private static final int CODE_URL_VALID_HOURS = 2;

    private static final int TASK_BATCH_SIZE = 100;

    /**
     * 订单状态机：只允许以下流转，终端状态不再对外流转。
     */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
            Map.<OrderStatus, Set<OrderStatus>>of(
                    OrderStatus.NOTPAY, EnumSet.of(
                            OrderStatus.SUCCESS, OrderStatus.CLOSED, OrderStatus.CANCEL),
                    OrderStatus.SUCCESS, EnumSet.of(
                            OrderStatus.REFUND_PROCESSING, OrderStatus.REFUND_SUCCESS),
                    OrderStatus.REFUND_PROCESSING, EnumSet.of(
                            OrderStatus.REFUND_SUCCESS, OrderStatus.REFUND_ABNORMAL),
                    OrderStatus.REFUND_ABNORMAL, EnumSet.of(
                            OrderStatus.REFUND_PROCESSING)
            );

    private final ProductMapper productMapper;

    /**
     * 创建订单：同一商品、同一支付方式、2 小时内且未支付的订单直接复用。
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrderByProductId(Long productId, PayType payType) {
        OrderInfo existing = lambdaQuery()
                .eq(OrderInfo::getProductId, productId)
                .eq(OrderInfo::getOrderStatus, OrderStatus.NOTPAY.getType())
                .eq(OrderInfo::getPaymentType, payType.getType())
                .ge(OrderInfo::getCreateTime, LocalDateTime.now().minusHours(CODE_URL_VALID_HOURS))
                .orderByDesc(OrderInfo::getCreateTime)
                .last("limit 1")
                .one();
        if (existing != null) {
            return existing;
        }

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException(404, "商品不存在: " + productId);
        }

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setTitle(product.getTitle());
        orderInfo.setOrderNo(OrderNoGenerator.orderNo());
        orderInfo.setProductId(productId);
        orderInfo.setTotalFee(product.getPrice());
        orderInfo.setOrderStatus(OrderStatus.NOTPAY.getType());
        orderInfo.setPaymentType(payType.getType());
        save(orderInfo);
        return orderInfo;
    }

    public void saveCodeUrl(String orderNo, String codeUrl) {
        lambdaUpdate()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getOrderStatus, OrderStatus.NOTPAY.getType())
                .set(OrderInfo::getCodeUrl, codeUrl)
                .set(OrderInfo::getUpdateTime, LocalDateTime.now())
                .update();
    }

    public List<OrderInfo> listOrderByCreateTimeDesc() {
        return lambdaQuery().orderByDesc(OrderInfo::getCreateTime).list();
    }

    /**
     * 统一状态流转入口：先校验流转合法性，再用 from 状态做条件更新。
     * 条件更新天然防并发覆盖，返回 false 表示当前状态已不是 from。
     */
    public boolean transit(String orderNo, PayType payType, OrderStatus from, OrderStatus to) {
        if (!ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
            throw new BizException("非法订单状态流转: " + from.getType() + " -> " + to.getType());
        }
        boolean updated = lambdaUpdate()
                .eq(OrderInfo::getOrderNo, orderNo)
                .eq(OrderInfo::getPaymentType, payType.getType())
                .eq(OrderInfo::getOrderStatus, from.getType())
                .set(OrderInfo::getOrderStatus, to.getType())
                .set(OrderInfo::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            log.warn("订单状态流转未生效 orderNo={}, paymentType={}, {} -> {}",
                    orderNo, payType.getType(), from.getType(), to.getType());
        }
        return updated;
    }

    public boolean markPaid(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.NOTPAY, OrderStatus.SUCCESS);
    }

    public boolean closeIfUnpaid(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.NOTPAY, OrderStatus.CLOSED);
    }

    public boolean cancelIfUnpaid(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.NOTPAY, OrderStatus.CANCEL);
    }

    public boolean markRefundProcessing(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.SUCCESS, OrderStatus.REFUND_PROCESSING)
                || transit(orderNo, payType, OrderStatus.REFUND_ABNORMAL, OrderStatus.REFUND_PROCESSING);
    }

    public boolean markRefundSuccess(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.REFUND_PROCESSING, OrderStatus.REFUND_SUCCESS)
                || transit(orderNo, payType, OrderStatus.SUCCESS, OrderStatus.REFUND_SUCCESS);
    }

    public boolean markRefundAbnormal(String orderNo, PayType payType) {
        return transit(orderNo, payType, OrderStatus.REFUND_PROCESSING, OrderStatus.REFUND_ABNORMAL);
    }

    public String getOrderStatus(String orderNo) {
        OrderInfo orderInfo = getOrderByOrderNo(orderNo);
        return orderInfo == null ? null : orderInfo.getOrderStatus();
    }

    public List<OrderInfo> getNoPayOrderByDuration(int minutes, PayType payType) {
        return lambdaQuery()
                .eq(OrderInfo::getOrderStatus, OrderStatus.NOTPAY.getType())
                .eq(OrderInfo::getPaymentType, payType.getType())
                .le(OrderInfo::getCreateTime, LocalDateTime.now().minusMinutes(minutes))
                .last("limit " + TASK_BATCH_SIZE)
                .list();
    }

    public OrderInfo getOrderByOrderNo(String orderNo) {
        return lambdaQuery()
                .eq(OrderInfo::getOrderNo, orderNo)
                .last("limit 1")
                .one();
    }
}
