package com.bmi.bot.core.product.service;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductConfigRequest;
import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<ProductCategoryResponse> listCategories(Criteria criteria, Pageable pageable);
    ProductConfigResponse getEligibilityConfig(String productCategoryId);
    ProductConfigResponse upsertEligibilityConfig(String productCategoryId, ProductConfigRequest request);
}
