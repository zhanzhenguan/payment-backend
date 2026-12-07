package com.zzg.payment.service;

import com.zzg.payment.domain.entity.Product;
import com.zzg.payment.mapper.ProductMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {
}
