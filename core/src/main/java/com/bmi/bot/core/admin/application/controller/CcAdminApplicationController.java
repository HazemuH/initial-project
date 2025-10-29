package com.bmi.bot.core.admin.application.controller;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.service.ApplicationAdminService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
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
import org.springframework.http.HttpHeaders;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cc/applications")
@RequiredArgsConstructor
@Tag(name = "CC Admin", description = "Admin endpoints for CC applications")
public class CcAdminApplicationController {

    private static final String CATEGORY = "CC";

    private final ApplicationAdminService service;
    private final ResponseService responseService;
    private final com.bmi.common.storage.ObjectStorageService objectStorageService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @GetMapping
    @PreAuthorize("hasPermission('CC_APPLICATION','READ')")
    @Operation(summary = "List CC applications")
    public ResponseEntity<ApiResponse<Page<ApplicationSummaryDto>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(service.list(CATEGORY, criteria, pageable), "OK"));
    }

    @GetMapping("/{applicationNo}")
    @PreAuthorize("hasPermission('CC_APPLICATION','READ')")
    @Operation(summary = "Get CC application by applicationNo")
    public ResponseEntity<ApiResponse<ApplicationDetailDto>> get(@PathVariable String applicationNo) {
        return responseService.toResponse(ApiResponse.success(service.get(CATEGORY, applicationNo), "OK"));
    }

    @GetMapping("/id/{id}")
    @PreAuthorize("hasPermission('CC_APPLICATION','READ')")
    @Operation(summary = "Get CC application by id")
    public ResponseEntity<ApiResponse<ApplicationDetailDto>> getById(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(service.getById(CATEGORY, id), "OK"));
    }

    @PutMapping("/{applicationNo}")
    @PreAuthorize("hasPermission('CC_APPLICATION','UPDATE')")
    @Operation(summary = "Update CC application payload (allowed fields per policy)")
    @Audit(menu = "CC_APPLICATION", action = "UPDATE")
    public ResponseEntity<ApiResponse<ApplicationDetailDto>> update(@PathVariable String applicationNo, @RequestBody String payloadJson) {
        return responseService.toResponse(ApiResponse.success(service.update(CATEGORY, applicationNo, payloadJson), "Updated"));
    }

    @GetMapping("/{applicationNo}/timeline")
    @PreAuthorize("hasPermission('CC_APPLICATION','READ')")
    @Operation(summary = "Get application timeline")
    public ResponseEntity<ApiResponse<Page<com.bmi.bot.core.publicapi.entity.ApplicationTimeline>>> timeline(@PathVariable String applicationNo, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(service.timeline(CATEGORY, applicationNo, pageable), "OK"));
    }

    @PutMapping("/{applicationNo}/approve")
    @PreAuthorize("hasPermission('CC_APPLICATION','DECIDE')")
    @Operation(summary = "Approve application")
    @Audit(menu = "CC_APPLICATION", action = "APPROVE")
    public ResponseEntity<ApiResponse<com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionOutcomeDto>> approve(@PathVariable String applicationNo, @RequestBody @Valid DecisionRequest req) {
        req.setDecision("APPROVE");
        var outcome = service.decide(CATEGORY, applicationNo, req);
        org.springframework.http.HttpStatus status = "REVISION_REQUESTED".equalsIgnoreCase(outcome.getAction())
            ? org.springframework.http.HttpStatus.ACCEPTED
            : org.springframework.http.HttpStatus.OK;
        return responseService.toResponse(ApiResponse.success(outcome, "OK"), status);
    }

    @PutMapping("/{applicationNo}/reject")
    @PreAuthorize("hasPermission('CC_APPLICATION','DECIDE')")
    @Operation(summary = "Reject application")
    @Audit(menu = "CC_APPLICATION", action = "REJECT")
    public ResponseEntity<ApiResponse<com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionOutcomeDto>> reject(@PathVariable String applicationNo, @RequestBody @Valid DecisionRequest req) {
        req.setDecision("REJECT");
        var outcome = service.decide(CATEGORY, applicationNo, req);
        return responseService.toResponse(ApiResponse.success(outcome, "Rejected"));
    }

    @PostMapping("/{applicationNo}/review")
    @PreAuthorize("hasPermission('CC_APPLICATION','UPDATE')")
    @Operation(summary = "Save draft review matrix for application")
    @Audit(menu = "CC_APPLICATION", action = "REVIEW_SAVE")
    public ResponseEntity<ApiResponse<Void>> saveReview(@PathVariable String applicationNo, @RequestBody @Valid com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.SaveReviewRequest req) {
        service.saveReview(CATEGORY, applicationNo, req, "admin");
        return responseService.toResponse(ApiResponse.success(null, "Saved"));
    }

    @GetMapping("/{applicationNo}/files/{docType}/{fileId}/preview")
    @PreAuthorize("hasPermission('CC_APPLICATION','READ')")
    @Operation(summary = "Stream application document preview")
    public void previewFile(
            @PathVariable String applicationNo,
            @PathVariable String docType,
            @PathVariable String fileId,
            @RequestParam(name = "expirySeconds", defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/" + CATEGORY + "/" + docType + "/" + fileId;
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping(value = "/export", produces = "text/csv")
    @PreAuthorize("hasPermission('CC_APPLICATION','EXPORT')")
    @Operation(summary = "Export CC applications as CSV")
    public ResponseEntity<byte[]> export(@CriteriaParam Criteria criteria) {
        byte[] csv = service.exportCsv(CATEGORY, criteria);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cc-applications.csv");
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        return ResponseEntity.ok().headers(headers).body(csv);
    }
}


