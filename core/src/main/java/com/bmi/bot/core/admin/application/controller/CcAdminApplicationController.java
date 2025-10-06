package com.bmi.bot.core.admin.application.controller;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.RevisionRequestDto;
import com.bmi.bot.core.admin.application.service.ApplicationAdminService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cc/applications")
@RequiredArgsConstructor
@Tag(name = "CC Admin", description = "Admin endpoints for CC applications")
public class CcAdminApplicationController {

    private static final String CATEGORY = "CC";

    private final ApplicationAdminService service;
    private final ResponseService responseService;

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

    @DeleteMapping("/{applicationNo}")
    @PreAuthorize("hasPermission('CC_APPLICATION','DELETE')")
    @Operation(summary = "Delete CC application")
    @Audit(menu = "CC_APPLICATION", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String applicationNo) {
        service.delete(CATEGORY, applicationNo);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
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
    public ResponseEntity<ApiResponse<ApplicationDetailDto>> approve(@PathVariable String applicationNo, @RequestBody @Valid DecisionRequest req) {
        req.setDecision("APPROVE");
        return responseService.toResponse(ApiResponse.success(service.decide(CATEGORY, applicationNo, req), "Approved"));
    }

    @PutMapping("/{applicationNo}/reject")
    @PreAuthorize("hasPermission('CC_APPLICATION','DECIDE')")
    @Operation(summary = "Reject application")
    @Audit(menu = "CC_APPLICATION", action = "REJECT")
    public ResponseEntity<ApiResponse<ApplicationDetailDto>> reject(@PathVariable String applicationNo, @RequestBody @Valid DecisionRequest req) {
        req.setDecision("REJECT");
        return responseService.toResponse(ApiResponse.success(service.decide(CATEGORY, applicationNo, req), "Rejected"));
    }

    @PostMapping("/{applicationNo}/revision/request")
    @PreAuthorize("hasPermission('CC_APPLICATION','UPDATE')")
    @Operation(summary = "Request revision (customer) with SLA")
    @Audit(menu = "CC_APPLICATION", action = "REVISION_REQUEST")
    public ResponseEntity<ApiResponse<Boolean>> revisionRequest(@PathVariable String applicationNo, @RequestBody @Valid RevisionRequestDto req) {
        return responseService.toResponse(ApiResponse.success(service.requestRevision(CATEGORY, applicationNo, req), "Requested"));
    }
}


