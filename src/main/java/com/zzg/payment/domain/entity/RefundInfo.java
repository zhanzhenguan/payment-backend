package com.zzg.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_refund_info")
public class RefundInfo extends BaseEntity {

    private String orderNo;

    private String refundNo;

    private String refundId;

    /**
     * 原订单金额，单位：分
     */
    private Integer totalFee;

    /**
     * 退款金额，单位：分
     */
    private Integer refund;

    private String reason;

    private String refundStatus;

    private String contentReturn;

    private String contentNotify;
}
