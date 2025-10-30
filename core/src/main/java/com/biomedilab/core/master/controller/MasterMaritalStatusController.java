package com.biomedilab.core.master.controller;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.service.MasterMaritalStatusService;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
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
@RequestMapping("/api/v1/master/marital-statuses")
@RequiredArgsConstructor
@Tag(name = "Master - Marital Statuses", description = "CRUD for master marital statuses")
public class MasterMaritalStatusController {

    private final MasterMaritalStatusService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('MASTER_MARITAL_STATUS','READ')")
    @Operation(summary = "List marital statuses")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("List MasterMaritalStatus");
        Page<MasterItemResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_MARITAL_STATUS','READ')")
    @Operation(summary = "Get marital status by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getById(@PathVariable String id) {
        log.info("Get MasterMaritalStatus by id: {}", id);
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('MASTER_MARITAL_STATUS','CREATE')")
    @Operation(summary = "Create marital status")
    @Audit(menu = "MASTER_MARITAL_STATUS", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> create(@Valid @RequestBody MasterItemRequest request) {
        log.info("Create MasterMaritalStatus");
        MasterItemResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_MARITAL_STATUS','UPDATE')")
    @Operation(summary = "Update marital status")
    @Audit(menu = "MASTER_MARITAL_STATUS", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> update(@PathVariable String id, @Valid @RequestBody MasterItemRequest request) {
        log.info("Update MasterMaritalStatus id={}", id);
        MasterItemResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_MARITAL_STATUS','DELETE')")
    @Operation(summary = "Delete marital status")
    @Audit(menu = "MASTER_MARITAL_STATUS", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        log.info("Delete MasterMaritalStatus id={}", id);
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


