package com.bmi.bot.core.publicapi.controller;

import com.bmi.common.storage.ObjectStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/media")
@RequiredArgsConstructor
@Tag(name = "Public Media", description = "Public media streaming endpoints (variant images)")
public class PublicMediaController {

    private final ObjectStorageService objectStorageService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @GetMapping("/{variantId}/cover/{fileId}/preview")
    @Operation(summary = "Preview variant cover image (public)")
    public void previewCover(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/cover/" + fileId;
        response.setHeader("Cache-Control", "public, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping("/{variantId}/benefits/logo/{fileId}/preview")
    @Operation(summary = "Preview benefit logo (public)")
    public void previewBenefitLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/benefit/logo/" + fileId;
        response.setHeader("Cache-Control", "public, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping("/{variantId}/cashbacks/logo/{fileId}/preview")
    @Operation(summary = "Preview cashback logo (public)")
    public void previewCashbackLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/cashback/logo/" + fileId;
        response.setHeader("Cache-Control", "public, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping("/{variantId}/fee/logo/{fileId}/preview")
    @Operation(summary = "Preview fee logo (public)")
    public void previewFeeLogo(
            @PathVariable String variantId,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/variant/" + variantId + "/fee/logo/" + fileId;
        response.setHeader("Cache-Control", "public, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }
}


