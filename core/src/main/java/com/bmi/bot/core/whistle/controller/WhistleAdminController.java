package com.bmi.bot.core.whistle.controller;

import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.service.WhistleService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/whistle")
@RequiredArgsConstructor
@Tag(name = "Whistleblowing Admin", description = "Admin endpoints for whistleblowing management")
public class WhistleAdminController {

    private final WhistleService service;
    private final ResponseService responseService;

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

    @PutMapping("/{id}/start")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Move report to IN_PROGRESS from NEED_ACTION")
    @Audit(menu = "WHISTLE", action = "START")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> start(@PathVariable String id, @RequestBody(required = false) com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        String note = body != null ? body.getNote() : null;
        return responseService.toResponse(ApiResponse.success(service.start(id, note), "Updated"));
    }

    @PutMapping("/{id}/retriage")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Move report to NEED_ACTION from IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "RETRIAGE")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> retriage(@PathVariable String id, @RequestBody com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.retriage(id, body != null ? body.getNote() : null), "Updated"));
    }

    @PutMapping("/{id}/solve")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Resolve report from IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "SOLVE")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> solve(@PathVariable String id, @RequestBody com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.solve(id, body != null ? body.getNote() : null), "Updated"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Reject report from NEED_ACTION or IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "REJECT")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> reject(@PathVariable String id, @RequestBody com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.reject(id, body != null ? body.getNote() : null), "Updated"));
    }

    @PutMapping("/{id}/reopen")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Reopen report from SOLVED to IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "REOPEN")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> reopen(@PathVariable String id, @RequestBody com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.reopen(id, body != null ? body.getNote() : null), "Updated"));
    }

    @PutMapping("/{id}/reconsider")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Reconsider report from REJECTED to IN_PROGRESS")
    @Audit(menu = "WHISTLE", action = "RECONSIDER")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> reconsider(@PathVariable String id, @RequestBody com.bmi.bot.core.whistle.dto.ActionNoteRequest body) {
        return responseService.toResponse(ApiResponse.success(service.reconsider(id, body != null ? body.getNote() : null), "Updated"));
    }
}
