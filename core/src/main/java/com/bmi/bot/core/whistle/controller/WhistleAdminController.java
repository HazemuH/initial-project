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

    @PutMapping("/{id}/status")
    @PreAuthorize("hasPermission('WHISTLE','UPDATE')")
    @Operation(summary = "Update report status")
    @Audit(menu = "WHISTLE", action = "UPDATE_STATUS")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> updateStatus(@PathVariable String id, @RequestParam String status) {
        return responseService.toResponse(responseService.success(service.updateStatus(id, status), "Updated"));
    }
}
