package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicMastersResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;
import com.bmi.bot.core.publicapi.service.PublicApplicationService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}")
@RequiredArgsConstructor
@Tag(name = "Public Applications", description = "Public endpoints for customer application flows")
public class PublicApplicationController {

    private final ResponseService responseService;
    private final PublicApplicationService publicApplicationService;

    @GetMapping("/bootstrap")
    @Operation(summary = "Bootstrap configuration and schema for the given category/variant")
    public ResponseEntity<ApiResponse<PublicBootstrapResponse>> bootstrap(
            @PathVariable String categoryCode,
            @RequestParam(required = false) String variant) {
        PublicBootstrapResponse payload = publicApplicationService.bootstrap(categoryCode, variant);
        return responseService.toResponse(ApiResponse.success(payload, "OK"));
    }

    @GetMapping("/coverage")
    @Operation(summary = "Check domicile coverage by postal code")
    public ResponseEntity<ApiResponse<PublicCoverageResponse>> coverage(
            @PathVariable String categoryCode,
            @RequestParam String postal) {
        PublicCoverageResponse resp = publicApplicationService.coverage(categoryCode, postal);
        return responseService.toResponse(ApiResponse.success(resp, "OK"));
    }

    @GetMapping("/masters")
    @Operation(summary = "Fetch small master lists by keys")
    public ResponseEntity<ApiResponse<PublicMastersResponse>> masters(
            @PathVariable String categoryCode,
            @RequestParam String keys) {
        PublicMastersResponse resp = publicApplicationService.masters(categoryCode, keys);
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


