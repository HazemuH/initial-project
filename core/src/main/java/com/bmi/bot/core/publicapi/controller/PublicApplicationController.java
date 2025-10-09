package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;
import com.bmi.bot.core.publicapi.service.PublicApplicationService;
import com.bmi.bot.core.systemparam.service.SystemParameterService;
import com.bmi.common.storage.ObjectStorageService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}")
@RequiredArgsConstructor
@Tag(name = "Public Applications", description = "Public endpoints for customer application flows")
public class PublicApplicationController {

    private final ResponseService responseService;
    private final PublicApplicationService publicApplicationService;
    private final ObjectMapper objectMapper;
    private final ObjectStorageService objectStorageService;
    private final SystemParameterService systemParameterService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @GetMapping("/bootstrap")
    @Operation(summary = "Bootstrap configuration and schema for the given category")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bootstrap(
            @PathVariable String categoryCode,
            HttpServletRequest request) {
        PublicBootstrapResponse payload = publicApplicationService.bootstrap(categoryCode);
        Map<String, Object> mapped = objectMapper.convertValue(payload, new TypeReference<Map<String, Object>>() {});
        ApiResponse<Map<String, Object>> resp = responseService.success(mapped, "OK");
        resp.withPath(request.getRequestURI());
        return responseService.toResponse(resp);
    }

    @GetMapping("/coverage")
    @Operation(summary = "Check domicile coverage by postal code")
    public ResponseEntity<ApiResponse<PublicCoverageResponse>> coverage(
            @PathVariable String categoryCode,
            @RequestParam String postal) {
        PublicCoverageResponse resp = publicApplicationService.coverage(categoryCode, postal);
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @PostMapping(path = "/files/{docType}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file and get fileId")
    public ResponseEntity<ApiResponse<Map<String, String>>> upload(
            @PathVariable String categoryCode,
            @RequestPart("file") MultipartFile file,
            @PathVariable String docType) {
        String fileId = publicApplicationService.storeFile(categoryCode, docType, file);
        return responseService.toResponse(ApiResponse.success(Map.of("fileId", fileId), "Uploaded"));
    }

    @GetMapping("/files/{docType}/{fileId}/url")
    @Operation(summary = "Get presigned URL for uploaded file")
    public ResponseEntity<ApiResponse<Map<String, String>>> fileUrl(
            @PathVariable String categoryCode,
            @PathVariable String docType,
            @PathVariable String fileId,
            @RequestParam(required = false) Integer expirySeconds) {
        if (expirySeconds == null) {
            int def = 300;
            try { expirySeconds = systemParameterService.getInt("upload.presign.expiry-seconds", def); }
            catch (Exception ignore) { expirySeconds = def; }
        }
        String extHint = ""; // extension unknown at runtime; prefix-match the object
        String keyPrefix = "public/" + categoryCode + "/" + docType + "/" + fileId + extHint;
        String bucket = publicBucket;
        java.net.URL url = objectStorageService.presignGetFirstMatch(bucket, keyPrefix, expirySeconds);
        Map<String, String> data = new java.util.HashMap<>();
        data.put("url", url.toString());
        return responseService.toResponse(ApiResponse.success(data, "OK"));
    }

    @GetMapping("/files/{docType}/{fileId}/preview")
    @Operation(summary = "Stream file preview without exposing storage credentials")
    public void preview(
            @PathVariable String categoryCode,
            @PathVariable String docType,
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/" + categoryCode + "/" + docType + "/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    @PostMapping("/applications")
    @Operation(summary = "Submit application (single-shot)")
    public ResponseEntity<ApiResponse<PublicApplicationSubmitResponse>> submit(
            @PathVariable String categoryCode,
            @Valid @RequestBody PublicApplicationSubmitRequest request) {
        PublicApplicationSubmitResponse resp = publicApplicationService.submit(categoryCode, request);
        return responseService.toResponse(ApiResponse.success(resp, "Submitted"));
    }

    @GetMapping("/applications/{applicationNo}/status")
    @Operation(summary = "Get application status and timeline")
    public ResponseEntity<ApiResponse<PublicApplicationStatusResponse>> status(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo) {
        PublicApplicationStatusResponse resp = publicApplicationService.status(categoryCode, applicationNo);
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @GetMapping("/applications/{applicationNo}/revision")
    @Operation(summary = "Get pending revision request items (if any)")
    public ResponseEntity<ApiResponse<PublicApplicationStatusResponse.RevisionInfo>> revisionGet(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo) {
        var info = publicApplicationService.getRevision(categoryCode, applicationNo);
        return responseService.toResponse(ApiResponse.success(info, "OK"));
    }

    @PostMapping("/applications/{applicationNo}/revision")
    @Operation(summary = "Submit revision for requested items")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> revisionSubmit(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo,
            @Valid @RequestBody PublicRevisionRequest request) {
        boolean ok = publicApplicationService.submitRevision(categoryCode, applicationNo, request);
        return responseService.toResponse(ApiResponse.success(Map.of("accepted", ok), "Accepted"));
    }
}


