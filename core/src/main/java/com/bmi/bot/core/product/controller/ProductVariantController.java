package com.bmi.bot.core.product.controller;

import com.bmi.bot.core.file.dto.FileUploadResponse;
import com.bmi.bot.core.product.dto.ProductVariantRequest;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.bot.core.product.service.ProductVariantService;
import com.bmi.bot.core.systemparam.service.SystemParameterService;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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

@RestController
@RequestMapping("/api/v1/variants")
@RequiredArgsConstructor
@Tag(name = "Product Variant", description = "Manage product variants")
public class ProductVariantController {

    private final ProductVariantService variantService;
    private final ResponseService responseService;
    private final ObjectStorageService objectStorageService;
    private final SystemParameterService systemParameterService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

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

    @PostMapping(path = "/{variantId}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload variant cover image", description = "Returns fileId for use in coverImageFileId")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCover(
            @PathVariable String variantId,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileId = java.util.UUID.randomUUID().toString();
        String key = "public/variant/" + variantId + "/cover/" + fileId + ext;
        objectStorageService.upload(publicBucket, key, file.getBytes(), file.getContentType());
        FileUploadResponse payload = new FileUploadResponse(fileId, original, file.getContentType(), file.getSize());
        return responseService.toResponse(responseService.success(payload, "Uploaded"));
    }

    @GetMapping("/{variantId}/cover/{fileId}/url")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get presigned URL for variant cover image")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> coverUrl(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String keyPrefix = "public/variant/" + variantId + "/cover/" + fileId;
        java.net.URL url = objectStorageService.presignGetFirstMatch(publicBucket, keyPrefix, expirySeconds);
        return responseService.toResponse(responseService.success(java.util.Map.of("url", url.toString()), "OK"));
    }

    @GetMapping("/{variantId}/cover/{fileId}/preview")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Stream variant cover image preview")
    public void previewCover(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/cover/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    // Benefit logo
    @PostMapping(path = "/{variantId}/benefits/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload benefit logo", description = "Returns fileId for use in benefits[].logoFileId")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadBenefitLogo(
            @PathVariable String variantId,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileId = java.util.UUID.randomUUID().toString();
        String key = "public/variant/" + variantId + "/benefit/logo/" + fileId + ext;
        objectStorageService.upload(publicBucket, key, file.getBytes(), file.getContentType());
        FileUploadResponse payload = new FileUploadResponse(fileId, original, file.getContentType(), file.getSize());
        return responseService.toResponse(responseService.success(payload, "Uploaded"));
    }

    @GetMapping("/{variantId}/benefits/logo/{fileId}/url")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get presigned URL for benefit logo")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> benefitLogoUrl(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String keyPrefix = "public/variant/" + variantId + "/benefit/logo/" + fileId;
        java.net.URL url = objectStorageService.presignGetFirstMatch(publicBucket, keyPrefix, expirySeconds);
        return responseService.toResponse(responseService.success(java.util.Map.of("url", url.toString()), "OK"));
    }

    @GetMapping("/{variantId}/benefits/logo/{fileId}/preview")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Stream benefit logo preview")
    public void previewBenefitLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/benefit/logo/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    // Cashback logo
    @PostMapping(path = "/{variantId}/cashbacks/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload cashback logo", description = "Returns fileId for use in cashbacks[].logoFileId")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCashbackLogo(
            @PathVariable String variantId,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileId = java.util.UUID.randomUUID().toString();
        String key = "public/variant/" + variantId + "/cashback/logo/" + fileId + ext;
        objectStorageService.upload(publicBucket, key, file.getBytes(), file.getContentType());
        FileUploadResponse payload = new FileUploadResponse(fileId, original, file.getContentType(), file.getSize());
        return responseService.toResponse(responseService.success(payload, "Uploaded"));
    }

    @GetMapping("/{variantId}/cashbacks/logo/{fileId}/url")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get presigned URL for cashback logo")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> cashbackLogoUrl(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String keyPrefix = "public/variant/" + variantId + "/cashback/logo/" + fileId;
        java.net.URL url = objectStorageService.presignGetFirstMatch(publicBucket, keyPrefix, expirySeconds);
        return responseService.toResponse(responseService.success(java.util.Map.of("url", url.toString()), "OK"));
    }

    @GetMapping("/{variantId}/cashbacks/logo/{fileId}/preview")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Stream cashback logo preview")
    public void previewCashbackLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/cashback/logo/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    // Fee logo
    @PostMapping(path = "/{variantId}/fee/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasPermission('PRODUCT','UPDATE')")
    @Operation(summary = "Upload fee logo", description = "Returns fileId for use in fee.logoFileId")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadFeeLogo(
            @PathVariable String variantId,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileId = java.util.UUID.randomUUID().toString();
        String key = "public/variant/" + variantId + "/fee/logo/" + fileId + ext;
        objectStorageService.upload(publicBucket, key, file.getBytes(), file.getContentType());
        FileUploadResponse payload = new FileUploadResponse(fileId, original, file.getContentType(), file.getSize());
        return responseService.toResponse(responseService.success(payload, "Uploaded"));
    }

    @GetMapping("/{variantId}/fee/logo/{fileId}/url")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Get presigned URL for fee logo")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> feeLogoUrl(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String keyPrefix = "public/variant/" + variantId + "/fee/logo/" + fileId;
        java.net.URL url = objectStorageService.presignGetFirstMatch(publicBucket, keyPrefix, expirySeconds);
        return responseService.toResponse(responseService.success(java.util.Map.of("url", url.toString()), "OK"));
    }

    @GetMapping("/{variantId}/fee/logo/{fileId}/preview")
    @PreAuthorize("hasPermission('PRODUCT','READ')")
    @Operation(summary = "Stream fee logo preview")
    public void previewFeeLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/fee/logo/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }
}
