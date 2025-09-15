package com.bmi.bot.core.product.service;

import com.bmi.bot.core.product.dto.ProductVariantRequest;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductVariantService {
    Page<ProductVariantResponse> list(Criteria criteria, Pageable pageable);
    ProductVariantResponse getById(String id);
    ProductVariantResponse create(ProductVariantRequest request);
    ProductVariantResponse update(String id, ProductVariantRequest request);
    void delete(String id);
}


