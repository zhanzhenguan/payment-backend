package com.zzg.payment.controller;

import com.zzg.payment.common.api.ApiResponse;
import com.zzg.payment.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product")
@Tag(name = "商品管理")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "商品列表")
    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> list() {
        return ApiResponse.ok(Map.of("productList", productService.list()));
    }
}
