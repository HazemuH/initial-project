package com.bmi.bot.core.product.controller;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductConfigRequest;
import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.bot.core.product.service.ProductService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product categories and configurations")
public class ProductController {

    private final ProductService productService;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "List product categories")
    public ResponseEntity<ApiResponse<Page<ProductCategoryResponse>>> list(
            @CriteriaParam Criteria criteria,
            Pageable pageable) {
        Page<ProductCategoryResponse> page = productService.listCategories(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{productId}/config")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get eligibility & requirements config by product category")
    public ResponseEntity<ApiResponse<ProductConfigResponse>> getConfig(@PathVariable String productId) {
        ProductConfigResponse resp = productService.getEligibilityConfig(productId);
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @PutMapping("/{productId}/config")
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upsert eligibility & requirements config")
    @Audit(menu = "PRODUCT", action = "CONFIG_UPSERT")
    public ResponseEntity<ApiResponse<ProductConfigResponse>> upsertConfig(
            @PathVariable String productId,
            @Valid @RequestBody ProductConfigRequest request) {
        ProductConfigResponse resp = productService.upsertEligibilityConfig(productId, request);
        return responseService.toResponse(ApiResponse.success(resp, "Saved"), HttpStatus.CREATED);
    }
}
