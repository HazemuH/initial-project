package com.bmi.bot.core.master.controller;

import com.bmi.bot.core.master.dto.MasterItemRequest;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.service.MasterCreditLimitBandService;
import com.bmi.common.audit.Audit;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@RestController
@RequestMapping("/api/v1/master/credit-limit-bands")
@RequiredArgsConstructor
@Tag(name = "Master - Credit Limit Bands", description = "CRUD for master credit limit bands")
public class MasterCreditLimitBandController {

    private final MasterCreditLimitBandService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('MASTER_CREDIT_LIMIT_BAND','READ')")
    @Operation(summary = "List credit limit bands")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("List MasterCreditLimitBand");
        Page<MasterItemResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_CREDIT_LIMIT_BAND','READ')")
    @Operation(summary = "Get credit limit band by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getById(@PathVariable String id) {
        log.info("Get MasterCreditLimitBand by id: {}", id);
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('MASTER_CREDIT_LIMIT_BAND','CREATE')")
    @Operation(summary = "Create credit limit band")
    @Audit(menu = "MASTER_CREDIT_LIMIT_BAND", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> create(@Valid @RequestBody MasterItemRequest request) {
        log.info("Create MasterCreditLimitBand");
        MasterItemResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_CREDIT_LIMIT_BAND','UPDATE')")
    @Operation(summary = "Update credit limit band")
    @Audit(menu = "MASTER_CREDIT_LIMIT_BAND", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> update(@PathVariable String id, @Valid @RequestBody MasterItemRequest request) {
        log.info("Update MasterCreditLimitBand id={}", id);
        MasterItemResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_CREDIT_LIMIT_BAND','DELETE')")
    @Operation(summary = "Delete credit limit band")
    @Audit(menu = "MASTER_CREDIT_LIMIT_BAND", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        log.info("Delete MasterCreditLimitBand id={}", id);
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


