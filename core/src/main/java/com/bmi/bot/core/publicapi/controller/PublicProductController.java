package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.bot.core.publicapi.service.PublicProductService;
import com.bmi.common.storage.ObjectStorageService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}/product")
@RequiredArgsConstructor
@Tag(name = "Public Product", description = "Public endpoints for product eligibility UI")
public class PublicProductController {

    private final ResponseService responseService;
    private final PublicProductService publicProductService;
    private final ObjectStorageService objectStorageService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @GetMapping("/config")
    @Operation(summary = "Get eligibility config by product category code")
    public ResponseEntity<ApiResponse<ProductConfigResponse>> getConfig(
            @PathVariable String categoryCode) {
        ProductConfigResponse resp = publicProductService.getEligibilityConfigByCategoryCode(categoryCode);
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @GetMapping("/logo/{fileId}/preview")
    @Operation(summary = "Preview step/logo image (public)")
    public void previewLogo(
            @PathVariable String categoryCode,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String categoryId = publicProductService.getCategoryIdByCode(categoryCode);
        String keyPrefix = "public/product/" + categoryId + "/logo/" + fileId;
        response.setHeader("Cache-Control", "public, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }
}


