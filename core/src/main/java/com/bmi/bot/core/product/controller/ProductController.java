package com.bmi.bot.core.product.controller;

import com.bmi.bot.core.file.dto.FileUploadResponse;
import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import com.bmi.bot.core.product.dto.ProductConfigRequest;
import com.bmi.bot.core.product.dto.ProductConfigResponse;
import com.bmi.bot.core.product.service.ProductService;
import com.bmi.bot.core.systemparam.service.SystemParameterService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.storage.ObjectStorageService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product categories and configurations")
public class ProductController {

    private final ProductService productService;
    private final ResponseService responseService;
    private final ObjectStorageService objectStorageService;
    private final SystemParameterService systemParameterService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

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

    @PostMapping(path = "/{productId}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload logo file", description = "Returns fileId for use in step.logoFileId")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadStepLogo(
            @PathVariable String productId,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileId = java.util.UUID.randomUUID().toString();
        String key = "public/product/" + productId + "/logo/" + fileId + ext;
        objectStorageService.upload(publicBucket, key, file.getBytes(), file.getContentType());
        FileUploadResponse payload = new FileUploadResponse(fileId, original, file.getContentType(), file.getSize());
        return responseService.toResponse(responseService.success(payload, "Uploaded"));
    }

    @GetMapping("/{productId}/logo/{fileId}/url")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get presigned URL for logo file")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> stepLogoUrl(
            @PathVariable String productId,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String keyPrefix = "public/product/" + productId + "/logo/" + fileId;
        java.net.URL url = objectStorageService.presignGetFirstMatch(publicBucket, keyPrefix, expirySeconds);
        return responseService.toResponse(responseService.success(java.util.Map.of("url", url.toString()), "OK"));
    }

    @GetMapping("/{productId}/logo/{fileId}/preview")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Stream logo preview")
    public void previewStepLogo(
            @PathVariable String productId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/product/" + productId + "/logo/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }
}
