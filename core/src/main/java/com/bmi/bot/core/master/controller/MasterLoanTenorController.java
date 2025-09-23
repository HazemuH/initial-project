package com.bmi.bot.core.master.controller;

import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.dto.MasterLoanTenorRequest;
import com.bmi.bot.core.master.service.MasterLoanTenorService;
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
@RequestMapping("/api/v1/master/loan-tenors")
@RequiredArgsConstructor
@Tag(name = "Master - Loan Tenors", description = "CRUD for master loan tenors")
public class MasterLoanTenorController {

    private final MasterLoanTenorService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('MASTER_LOAN_TENOR','READ')")
    @Operation(summary = "List loan tenors")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("List MasterLoanTenor");
        Page<MasterItemResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_LOAN_TENOR','READ')")
    @Operation(summary = "Get loan tenor by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getById(@PathVariable String id) {
        log.info("Get MasterLoanTenor by id: {}", id);
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('MASTER_LOAN_TENOR','CREATE')")
    @Operation(summary = "Create loan tenor")
    @Audit(menu = "MASTER_LOAN_TENOR", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> create(@Valid @RequestBody MasterLoanTenorRequest request) {
        log.info("Create MasterLoanTenor");
        MasterItemResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_LOAN_TENOR','UPDATE')")
    @Operation(summary = "Update loan tenor")
    @Audit(menu = "MASTER_LOAN_TENOR", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> update(@PathVariable String id, @Valid @RequestBody MasterLoanTenorRequest request) {
        log.info("Update MasterLoanTenor id={}", id);
        MasterItemResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_LOAN_TENOR','DELETE')")
    @Operation(summary = "Delete loan tenor")
    @Audit(menu = "MASTER_LOAN_TENOR", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        log.info("Delete MasterLoanTenor id={}", id);
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


