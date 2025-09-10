package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.dto.FieldMasterDto;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.mapper.ApplicationMapper;
import com.bmi.bot.core.application.service.FieldMasterService;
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

import java.util.List;

/**
 * REST Controller for Field Master management
 * Manages dynamic form field configurations for BOT applications
 * Following gateway controller patterns
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/fields")
@RequiredArgsConstructor
@Tag(name = "Field Master Management", description = "APIs for managing dynamic form field configurations")
public class FieldMasterController {
    
    private final FieldMasterService fieldMasterService;
    private final ResponseService responseService;
    private final ApplicationMapper applicationMapper;
    
    @GetMapping
    @Operation(summary = "Get all field masters with pagination and filtering")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<Page<FieldMaster>>> getAllFieldMasters(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting field masters with criteria: {} and pagination: {}", criteria, pageable);
        Page<FieldMaster> fieldMasters = fieldMasterService.getFieldMasters(criteria, pageable);
        return responseService.toResponse(responseService.success(fieldMasters, "Field masters retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get field master by ID")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<FieldMaster>> getFieldMasterById(@PathVariable String id) {
        log.info("Getting field master by ID: {}", id);
        FieldMaster fieldMaster = fieldMasterService.getFieldMasterById(id)
            .orElseThrow(() -> new IllegalArgumentException("Field master not found: " + id));
        return responseService.toResponse(responseService.success(fieldMaster, "Field master retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}")
    @Operation(summary = "Get all fields for a product")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldMaster>>> getFieldsByProduct(@PathVariable String productId) {
        log.info("Getting fields for product: {}", productId);
        List<FieldMaster> fields = fieldMasterService.getFieldsByProduct(productId);
        return responseService.toResponse(responseService.success(fields, "Fields retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/customer/steps")
    @Operation(summary = "Get customer steps for a product")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<Integer>>> getCustomerStepsByProduct(@PathVariable String productId) {
        log.info("Getting customer steps for product: {}", productId);
        List<Integer> steps = fieldMasterService.getCustomerStepsByProduct(productId);
        return responseService.toResponse(responseService.success(steps, "Customer steps retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/customer/step/{stepNumber}")
    @Operation(summary = "Get customer fields by product and step")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldMaster>>> getCustomerFieldsByProductAndStep(
            @PathVariable String productId, 
            @PathVariable Integer stepNumber) {
        log.info("Getting customer fields for product: {} step: {}", productId, stepNumber);
        List<FieldMaster> fields = fieldMasterService.getCustomerFieldsByProductAndStep(productId, stepNumber);
        return responseService.toResponse(responseService.success(fields, "Customer fields retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/admin/steps")
    @Operation(summary = "Get admin steps for a product")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<Integer>>> getAdminStepsByProduct(@PathVariable String productId) {
        log.info("Getting admin steps for product: {}", productId);
        List<Integer> steps = fieldMasterService.getAdminStepsByProduct(productId);
        return responseService.toResponse(responseService.success(steps, "Admin steps retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/admin/step/{stepNumber}")
    @Operation(summary = "Get admin fields by product and step")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldMaster>>> getAdminFieldsByProductAndStep(
            @PathVariable String productId, 
            @PathVariable Integer stepNumber) {
        log.info("Getting admin fields for product: {} step: {}", productId, stepNumber);
        List<FieldMaster> fields = fieldMasterService.getAdminFieldsByProductAndStep(productId, stepNumber);
        return responseService.toResponse(responseService.success(fields, "Admin fields retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/sensitive")
    @Operation(summary = "Get sensitive fields for a product")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldMaster>>> getSensitiveFieldsByProduct(@PathVariable String productId) {
        log.info("Getting sensitive fields for product: {}", productId);
        List<FieldMaster> fields = fieldMasterService.getSensitiveFieldsByProduct(productId);
        return responseService.toResponse(responseService.success(fields, "Sensitive fields retrieved successfully"));
    }
    
    @PostMapping
    @Operation(summary = "Create new field master")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'CREATE')")
    public ResponseEntity<ApiResponse<FieldMaster>> createFieldMaster(@Valid @RequestBody FieldMaster fieldMaster) {
        log.info("Creating new field master: {}", fieldMaster.getFieldName());
        FieldMaster createdFieldMaster = fieldMasterService.createFieldMaster(fieldMaster);
        return responseService.toResponse(responseService.success(createdFieldMaster, "Field master created successfully"));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update existing field master")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'UPDATE')")
    public ResponseEntity<ApiResponse<FieldMaster>> updateFieldMaster(
            @PathVariable String id, 
            @Valid @RequestBody FieldMaster fieldMaster) {
        log.info("Updating field master: {}", id);
        FieldMaster updatedFieldMaster = fieldMasterService.updateFieldMaster(id, fieldMaster);
        return responseService.toResponse(responseService.success(updatedFieldMaster, "Field master updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete field master")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteFieldMaster(@PathVariable String id) {
        log.info("Deleting field master: {}", id);
        fieldMasterService.deleteFieldMaster(id);
        return responseService.toResponse(responseService.success(null, "Field master deleted successfully"));
    }
    
    @GetMapping("/product/{productId}/customer/step/{stepNumber}/count")
    @Operation(summary = "Count customer fields in step")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<Long>> countCustomerFieldsByStep(
            @PathVariable String productId, 
            @PathVariable Integer stepNumber) {
        log.info("Counting customer fields for product: {} step: {}", productId, stepNumber);
        Long count = fieldMasterService.countCustomerFieldsByStep(productId, stepNumber);
        return responseService.toResponse(responseService.success(count, "Count retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/admin/step/{stepNumber}/count")
    @Operation(summary = "Count admin fields in step")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<Long>> countAdminFieldsByStep(
            @PathVariable String productId, 
            @PathVariable Integer stepNumber) {
        log.info("Counting admin fields for product: {} step: {}", productId, stepNumber);
        Long count = fieldMasterService.countAdminFieldsByStep(productId, stepNumber);
        return responseService.toResponse(responseService.success(count, "Count retrieved successfully"));
    }
    
    // Frontend-Optimized Endpoints
    
    @GetMapping("/details")
    @Operation(summary = "Get all field masters with complete details for frontend rendering")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<Page<FieldMasterDto>>> getFieldMastersWithDetails(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting field masters with complete details - criteria: {} pagination: {}", criteria, pageable);
        Page<FieldMaster> fieldMasters = fieldMasterService.getFieldMasters(criteria, pageable);
        Page<FieldMasterDto> fieldMasterDtos = fieldMasters.map(applicationMapper::toFieldMasterDto);
        return responseService.toResponse(responseService.success(fieldMasterDtos, "Field masters with details retrieved successfully"));
    }
    
    @GetMapping("/{id}/details")
    @Operation(summary = "Get field master by ID with complete details for frontend rendering")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<FieldMasterDto>> getFieldMasterDetails(@PathVariable String id) {
        log.info("Getting field master details by ID: {}", id);
        FieldMaster fieldMaster = fieldMasterService.getFieldMasterById(id)
            .orElseThrow(() -> new IllegalArgumentException("Field master not found: " + id));
        FieldMasterDto fieldMasterDto = applicationMapper.toFieldMasterDto(fieldMaster);
        return responseService.toResponse(responseService.success(fieldMasterDto, "Field master details retrieved successfully"));
    }
    
    @GetMapping("/product/{productId}/form-config")
    @Operation(summary = "Get complete form configuration for product with all fields organized by steps")
    @PreAuthorize("hasPermission('FIELD_MASTER', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldMasterDto>>> getProductFormConfig(@PathVariable String productId) {
        log.info("Getting form configuration for product: {}", productId);
        List<FieldMaster> fieldMasters = fieldMasterService.getFieldsByProduct(productId);
        List<FieldMasterDto> fieldMasterDtos = fieldMasters.stream()
            .map(applicationMapper::toFieldMasterDto)
            .toList();
        return responseService.toResponse(responseService.success(fieldMasterDtos, "Product form configuration retrieved successfully"));
    }
}