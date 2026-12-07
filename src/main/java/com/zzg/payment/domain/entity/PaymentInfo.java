package com.zzg.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_payment_info")
public class PaymentInfo extends BaseEntity {

    private String orderNo;

    private String transactionId;

    private String paymentType;

    private String tradeType;

    private String tradeState;

    /**
     * 用户实付金额，单位：分
     */
    private Integer payerTotal;

    private String content;
}
