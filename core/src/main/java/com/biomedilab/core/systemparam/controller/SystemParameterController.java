package com.biomedilab.core.systemparam.controller;

import com.biomedilab.core.systemparam.dto.SystemParamCreateRequest;
import com.biomedilab.core.systemparam.dto.SystemParamResponse;
import com.biomedilab.core.systemparam.dto.SystemParamUpdateRequest;
import com.biomedilab.core.systemparam.service.SystemParameterService;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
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
@RequestMapping("/api/v1/system-params")
@RequiredArgsConstructor
@Tag(name = "System Parameters", description = "CRUD for runtime non-secret system parameters")
public class SystemParameterController {

    private final SystemParameterService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('SYSTEM_PARAMETER','READ')")
    @Operation(summary = "List system parameters")
    public ResponseEntity<ApiResponse<Page<SystemParamResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(service.list(criteria, pageable), "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('SYSTEM_PARAMETER','READ')")
    @Operation(summary = "Get system parameter by id")
    public ResponseEntity<ApiResponse<SystemParamResponse>> get(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('SYSTEM_PARAMETER','CREATE')")
    @Operation(summary = "Create system parameter")
    @Audit(menu = "SYSTEM_PARAMETER", action = "CREATE")
    public ResponseEntity<ApiResponse<SystemParamResponse>> create(@Valid @RequestBody SystemParamCreateRequest req) {
        return responseService.toResponse(ApiResponse.success(service.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('SYSTEM_PARAMETER','UPDATE')")
    @Operation(summary = "Update system parameter")
    @Audit(menu = "SYSTEM_PARAMETER", action = "UPDATE")
    public ResponseEntity<ApiResponse<SystemParamResponse>> update(@PathVariable String id, @Valid @RequestBody SystemParamUpdateRequest req) {
        return responseService.toResponse(ApiResponse.success(service.update(id, req), "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('SYSTEM_PARAMETER','DELETE')")
    @Operation(summary = "Delete system parameter")
    @Audit(menu = "SYSTEM_PARAMETER", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


