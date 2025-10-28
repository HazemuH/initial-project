package com.bmi.bot.core.whistle.controller;

import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.dto.WhistleStatusHistoryResponse;
import com.bmi.bot.core.whistle.service.WhistleService;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/whistle")
@RequiredArgsConstructor
@Tag(name = "Whistleblowing Admin", description = "Admin endpoints for whistleblowing management")
public class WhistleAdminController {

    private final WhistleService service;
    private final ResponseService responseService;
    private final ObjectStorageService objectStorageService;
    @Value("${storage.s3.bucket-public}")
    private String publicBucket;

    @GetMapping
    @PreAuthorize("hasPermission('WHISTLE','READ')")
    @Operation(summary = "List reports")
    public ResponseEntity<ApiResponse<Page<WhistleReportResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(responseService.success(service.list(criteria, pageable), "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('WHISTLE','READ')")
    @Operation(summary = "Get report by id")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> getById(@PathVariable String id) {
        return responseService.toResponse(responseService.success(service.getById(id), "OK"));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasPermission('WHISTLE','READ')")
    @Operation(summary = "Get status history by report id")
    public ResponseEntity<ApiResponse<org.springframework.data.domain.Page<WhistleStatusHistoryResponse>>> history(@PathVariable String id, Pageable pageable) {
        return responseService.toResponse(responseService.success(service.listHistory(id, pageable), "OK"));
    }

    @PutMapping("/{id}/start")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Move report to IN_PROGRESS from NEED_ACTION")
    @Audit(menu = "WHISTLE", action = "START")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> start(@PathVariable String id, @RequestBody @Valid com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.start(id, body.getNote()), "Updated"));
    }

    @PutMapping("/{id}/solve")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Resolve report from IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "SOLVE")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> solve(@PathVariable String id, @RequestBody @Valid com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.solve(id, body.getNote()), "Updated"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Reject report from NEED_ACTION or IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "REJECT")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> reject(@PathVariable String id, @RequestBody @Valid com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.reject(id, body.getNote()), "Updated"));
    }

    @GetMapping("/files/{fileId}/preview")
    @PreAuthorize("hasPermission('WHISTLE','READ')")
    @Operation(summary = "Preview whistle attachment (admin)")
    public void previewFile(
            @PathVariable String fileId,
            @RequestParam(defaultValue = "300") int expirySeconds,
            HttpServletResponse response) throws java.io.IOException {
        String keyPrefix = "public/whistle/" + fileId; // ext unknown, use prefix matching
        response.setHeader("Cache-Control", "private, max-age=" + expirySeconds);
        String contentType = objectStorageService.firstMatchContentType(publicBucket, keyPrefix);
        response.setContentType(contentType);
        objectStorageService.streamFirstMatch(publicBucket, keyPrefix, response.getOutputStream());
        response.flushBuffer();
    }
}
