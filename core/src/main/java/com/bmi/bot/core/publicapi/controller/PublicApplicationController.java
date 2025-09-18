package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicMastersResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}")
@RequiredArgsConstructor
@Tag(name = "Public Applications", description = "Public endpoints for customer application flows")
public class PublicApplicationController {

    private final ResponseService responseService;

    @GetMapping("/bootstrap")
    @Operation(summary = "Bootstrap configuration and schema for the given category/variant")
    public ResponseEntity<ApiResponse<PublicBootstrapResponse>> bootstrap(
            @PathVariable String categoryCode,
            @RequestParam(required = false) String variant) {
        // Placeholder minimal response; to be implemented with real composition
        PublicBootstrapResponse payload = new PublicBootstrapResponse();
        payload.setConfigVersion(categoryCode.toLowerCase() + "-bootstrap-1");
        return responseService.toResponse(ApiResponse.success(payload, "OK"));
    }

    @GetMapping("/coverage")
    @Operation(summary = "Check domicile coverage by postal code")
    public ResponseEntity<ApiResponse<PublicCoverageResponse>> coverage(
            @PathVariable String categoryCode,
            @RequestParam String postal) {
        PublicCoverageResponse resp = new PublicCoverageResponse();
        resp.setCovered(true);
        resp.setAreaName("Sample Area");
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @GetMapping("/masters")
    @Operation(summary = "Fetch small master lists by keys")
    public ResponseEntity<ApiResponse<PublicMastersResponse>> masters(
            @PathVariable String categoryCode,
            @RequestParam String keys) {
        PublicMastersResponse resp = new PublicMastersResponse();
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @PostMapping(path = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file and get fileId")
    public ResponseEntity<ApiResponse<Map<String, String>>> upload(
            @PathVariable String categoryCode,
            @RequestPart("file") byte[] file,
            @RequestPart("docType") String docType) {
        // Stub: in real impl use storage service, re-use existing FileController if needed
        return responseService.toResponse(ApiResponse.success(Map.of("fileId", java.util.UUID.randomUUID().toString()), "Uploaded"));
    }

    @PostMapping("/applications")
    @Operation(summary = "Submit application (single-shot)")
    public ResponseEntity<ApiResponse<PublicApplicationSubmitResponse>> submit(
            @PathVariable String categoryCode,
            @Valid @RequestBody PublicApplicationSubmitRequest request) {
        PublicApplicationSubmitResponse resp = new PublicApplicationSubmitResponse(
                categoryCode + "-" + java.util.UUID.randomUUID(), java.time.OffsetDateTime.now().toString());
        return responseService.toResponse(ApiResponse.success(resp, "Submitted"));
    }

    @GetMapping("/applications/{applicationNo}/status")
    @Operation(summary = "Get application status and timeline")
    public ResponseEntity<ApiResponse<PublicApplicationStatusResponse>> status(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo) {
        PublicApplicationStatusResponse resp = new PublicApplicationStatusResponse();
        resp.setStatus("IN_REVIEW");
        resp.setLastUpdateUtc(java.time.OffsetDateTime.now().toString());
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @GetMapping("/applications/{applicationNo}/revision")
    @Operation(summary = "Get pending revision request items (if any)")
    public ResponseEntity<ApiResponse<PublicApplicationStatusResponse.RevisionInfo>> revisionGet(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo) {
        return responseService.toResponse(ApiResponse.success(null, "OK"));
    }

    @PostMapping("/applications/{applicationNo}/revision")
    @Operation(summary = "Submit revision for requested items")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> revisionSubmit(
            @PathVariable String categoryCode,
            @PathVariable String applicationNo,
            @Valid @RequestBody PublicRevisionRequest request) {
        return responseService.toResponse(ApiResponse.success(Map.of("accepted", Boolean.TRUE), "Accepted"));
    }
}


