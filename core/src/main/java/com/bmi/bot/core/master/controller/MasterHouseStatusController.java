package com.bmi.bot.core.master.controller;

import com.bmi.bot.core.master.dto.MasterItemRequest;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.service.MasterHouseStatusService;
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
@RequestMapping("/api/v1/master/house-statuses")
@RequiredArgsConstructor
@Tag(name = "Master - House Statuses", description = "CRUD for master house statuses")
public class MasterHouseStatusController {

    private final MasterHouseStatusService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('MASTER_HOUSE_STATUS','READ')")
    @Operation(summary = "List house statuses")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("List MasterHouseStatus");
        Page<MasterItemResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_HOUSE_STATUS','READ')")
    @Operation(summary = "Get house status by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getById(@PathVariable String id) {
        log.info("Get MasterHouseStatus by id: {}", id);
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('MASTER_HOUSE_STATUS','CREATE')")
    @Operation(summary = "Create house status")
    @Audit(menu = "MASTER_HOUSE_STATUS", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> create(@Valid @RequestBody MasterItemRequest request) {
        log.info("Create MasterHouseStatus");
        MasterItemResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_HOUSE_STATUS','UPDATE')")
    @Operation(summary = "Update house status")
    @Audit(menu = "MASTER_HOUSE_STATUS", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> update(@PathVariable String id, @Valid @RequestBody MasterItemRequest request) {
        log.info("Update MasterHouseStatus id={}", id);
        MasterItemResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('MASTER_HOUSE_STATUS','DELETE')")
    @Operation(summary = "Delete house status")
    @Audit(menu = "MASTER_HOUSE_STATUS", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        log.info("Delete MasterHouseStatus id={}", id);
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


