package com.bmi.bot.core.master.controller;

import com.bmi.bot.core.master.dto.MasterItemRequest;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.service.MasterAutodebitModeService;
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
@RequestMapping("/api/v1/master/autodebit-modes")
@RequiredArgsConstructor
@Tag(name = "Master - Autodebit Modes", description = "CRUD for master autodebit modes")
public class MasterAutodebitModeController {

    private final MasterAutodebitModeService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('MASTER_AUTODEBIT_MODE','READ')")
    @Operation(summary = "List autodebit modes")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        Page<MasterItemResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_AUTODEBIT_MODE','READ')")
    @Operation(summary = "Get autodebit mode by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getById(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('MASTER_AUTODEBIT_MODE','CREATE')")
    @Operation(summary = "Create autodebit mode")
    @Audit(menu = "MASTER_AUTODEBIT_MODE", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> create(@Valid @RequestBody MasterItemRequest request) {
        MasterItemResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_AUTODEBIT_MODE','UPDATE')")
    @Operation(summary = "Update autodebit mode")
    @Audit(menu = "MASTER_AUTODEBIT_MODE", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> update(@PathVariable String id, @Valid @RequestBody MasterItemRequest request) {
        MasterItemResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_AUTODEBIT_MODE','DELETE')")
    @Operation(summary = "Delete autodebit mode")
    @Audit(menu = "MASTER_AUTODEBIT_MODE", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


