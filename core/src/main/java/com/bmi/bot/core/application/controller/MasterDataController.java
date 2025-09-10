package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.entity.MasterDataSource;
import com.bmi.bot.core.application.service.MasterDataService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Master Data management
 * Provides dropdown data for dynamic form fields
 * Following gateway controller patterns
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/master-data")
@RequiredArgsConstructor
@Tag(name = "Master Data Management", description = "APIs for managing dropdown field data sources")
public class MasterDataController {
    
    private final MasterDataService masterDataService;
    private final ResponseService responseService;
    
    @GetMapping("/sources")
    @Operation(summary = "Get all active master data sources")
    @PreAuthorize("hasPermission('MASTER_DATA', 'READ')")
    public ResponseEntity<ApiResponse<List<MasterDataSource>>> getAllSources() {
        log.info("Getting all active master data sources");
        List<MasterDataSource> sources = masterDataService.getAllActiveSources();
        return responseService.toResponse(responseService.success(sources, "Master data sources retrieved successfully"));
    }
    
    @GetMapping("/sources/{sourceName}")
    @Operation(summary = "Get master data source by name")
    @PreAuthorize("hasPermission('MASTER_DATA', 'READ')")
    public ResponseEntity<ApiResponse<MasterDataSource>> getSourceByName(@PathVariable String sourceName) {
        log.info("Getting master data source by name: {}", sourceName);
        MasterDataSource source = masterDataService.getSourceByName(sourceName)
            .orElseThrow(() -> new IllegalArgumentException("Master data source not found: " + sourceName));
        return responseService.toResponse(responseService.success(source, "Master data source retrieved successfully"));
    }
    
    @GetMapping("/{sourceName}")
    @Operation(summary = "Get dropdown data from master data source")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMasterData(
            @PathVariable String sourceName,
            @RequestParam(required = false) Map<String, String> params) {
        log.info("Getting master data from source: {} with params: {}", sourceName, params);
        List<Map<String, Object>> data = masterDataService.getMasterData(sourceName, params);
        return responseService.toResponse(responseService.success(data, "Master data retrieved successfully"));
    }
    
    @GetMapping("/loan-purposes")
    @Operation(summary = "Get loan purpose options")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLoanPurposes(
            @RequestParam(required = false) String productType) {
        log.info("Getting loan purposes for product type: {}", productType);
        Map<String, String> params = productType != null ? Map.of("product_type", productType) : Map.of();
        List<Map<String, Object>> data = masterDataService.getMasterData("loan_purposes", params);
        return responseService.toResponse(responseService.success(data, "Loan purposes retrieved successfully"));
    }
    
    @GetMapping("/employment-types")
    @Operation(summary = "Get employment type options")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getEmploymentTypes() {
        log.info("Getting employment types");
        List<Map<String, Object>> data = masterDataService.getMasterData("employment_types", Map.of());
        return responseService.toResponse(responseService.success(data, "Employment types retrieved successfully"));
    }
    
    @GetMapping("/banks")
    @Operation(summary = "Get bank options")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBanks(
            @RequestParam(required = false) String type) {
        log.info("Getting banks with type: {}", type);
        Map<String, String> params = type != null ? Map.of("type", type) : Map.of();
        List<Map<String, Object>> data = masterDataService.getMasterData("banks", params);
        return responseService.toResponse(responseService.success(data, "Banks retrieved successfully"));
    }
    
    @GetMapping("/provinces")
    @Operation(summary = "Get province options")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getProvinces() {
        log.info("Getting provinces");
        List<Map<String, Object>> data = masterDataService.getMasterData("provinces", Map.of());
        return responseService.toResponse(responseService.success(data, "Provinces retrieved successfully"));
    }
    
    @GetMapping("/cities")
    @Operation(summary = "Get city options")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCities(
            @RequestParam(required = false) String provinceCode) {
        log.info("Getting cities for province: {}", provinceCode);
        Map<String, String> params = provinceCode != null ? Map.of("province_code", provinceCode) : Map.of();
        List<Map<String, Object>> data = masterDataService.getMasterData("cities", params);
        return responseService.toResponse(responseService.success(data, "Cities retrieved successfully"));
    }
    
    @PostMapping("/sources/{sourceName}/refresh")
    @Operation(summary = "Refresh master data source cache")
    @PreAuthorize("hasPermission('MASTER_DATA', 'UPDATE')")
    public ResponseEntity<ApiResponse<Void>> refreshSourceCache(@PathVariable String sourceName) {
        log.info("Refreshing cache for master data source: {}", sourceName);
        masterDataService.refreshSourceCache(sourceName);
        return responseService.toResponse(responseService.success(null, "Cache refreshed successfully"));
    }
}