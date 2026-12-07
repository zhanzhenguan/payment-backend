package com.zzg.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order_info")
public class OrderInfo extends BaseEntity {

    private String title;

    private String orderNo;

    private Long userId;

    private Long productId;

    /**
     * 订单金额，单位：分
     */
    private Integer totalFee;

    private String codeUrl;

    private String orderStatus;

    private String paymentType;
}
