package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.bot.core.product.entity.ProductCategory;
import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.service.ProductService;
import com.bmi.bot.core.publicapi.service.PublicProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublicProductServiceImpl implements PublicProductService {

    private final ProductCategoryRepository categoryRepository;
    private final ProductService productService;

    @Override
    @Transactional(readOnly = true)
    public ProductConfigResponse getEligibilityConfigByCategoryCode(String categoryCode) {
        ProductCategory category = categoryRepository.findByCode(categoryCode)
            .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + categoryCode));
        return productService.getEligibilityConfig(category.getId());
    }

    @Override
    public String getCategoryIdByCode(String categoryCode) {
        return categoryRepository.findByCode(categoryCode)
            .map(ProductCategory::getId)
            .orElseThrow(() -> new IllegalArgumentException("Product category not found: " + categoryCode));
    }
}


