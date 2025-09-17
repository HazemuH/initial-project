package com.bmi.bot.core.product.controller;

import com.bmi.bot.core.product.dto.ProductVariantRequest;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.bot.core.product.service.ProductVariantService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/variants")
@RequiredArgsConstructor
@Tag(name = "Product Variant", description = "Manage product variants")
public class ProductVariantController {

    private final ProductVariantService variantService;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "List product variants")
    public ResponseEntity<ApiResponse<Page<ProductVariantResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        Page<ProductVariantResponse> page = variantService.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get product variant by id")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> getById(@PathVariable String id) {
        ProductVariantResponse r = variantService.getById(id);
        return responseService.toResponse(ApiResponse.success(r, "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Create product variant")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> create(@Valid @RequestBody ProductVariantRequest request) {
        ProductVariantResponse r = variantService.create(request);
        return responseService.toResponse(ApiResponse.success(r, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Update product variant")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> update(@PathVariable String id, @Valid @RequestBody ProductVariantRequest request) {
        ProductVariantResponse r = variantService.update(id, request);
        return responseService.toResponse(ApiResponse.success(r, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Delete product variant")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        variantService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


