package com.zzg.payment.controller;

import com.zzg.payment.common.api.ApiResponse;
import com.zzg.payment.common.enums.OrderStatus;
import com.zzg.payment.service.OrderInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order-info")
@Tag(name = "订单管理")
public class OrderInfoController {

    private final OrderInfoService orderInfoService;

    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> list() {
        return ApiResponse.ok(Map.of("list", orderInfoService.listOrderByCreateTimeDesc()));
    }

    @Operation(summary = "查询本地订单状态")
    @GetMapping("/query-order-status/{orderNo}")
    public ApiResponse<Void> queryOrderStatus(@PathVariable String orderNo) {
        String orderStatus = orderInfoService.getOrderStatus(orderNo);
        if (OrderStatus.SUCCESS.getType().equals(orderStatus)) {
            return ApiResponse.of(0, "支付成功", null);
        }
        return ApiResponse.of(101, "支付中......", null);
    }
}
