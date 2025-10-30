package com.biomedilab.core.master.controller;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.service.GeoCityService;
import com.biomedilab.core.master.service.GeoDistrictService;
import com.biomedilab.core.master.service.GeoProvinceService;
import com.biomedilab.core.master.service.GeoVillageService;
import com.biomedilab.core.master.service.GeoZipService;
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
@RequestMapping("/api/v1/master")
@RequiredArgsConstructor
@Tag(name = "Master - Geo", description = "CRUD for provinces/cities/districts/villages/zips")
public class MasterGeoController {

    private final GeoProvinceService provinceService;
    private final GeoCityService cityService;
    private final GeoDistrictService districtService;
    private final GeoVillageService villageService;
    private final GeoZipService zipService;
    private final ResponseService responseService;

    // Provinces
    @GetMapping("/provinces")
    @PreAuthorize("hasPermission('MASTER_GEO_PROVINCE','READ')")
    @Operation(summary = "List provinces")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> listProvinces(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(provinceService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/provinces/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_PROVINCE','READ')")
    @Operation(summary = "Get province by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getProvince(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(provinceService.getById(id), "OK"));
    }

    @PostMapping("/provinces")
    @PreAuthorize("hasPermission('MASTER_GEO_PROVINCE','CREATE')")
    @Operation(summary = "Create province")
    @Audit(menu = "MASTER_GEO_PROVINCE", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> createProvince(@Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(provinceService.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/provinces/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_PROVINCE','UPDATE')")
    @Operation(summary = "Update province")
    @Audit(menu = "MASTER_GEO_PROVINCE", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> updateProvince(@PathVariable String id, @Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(provinceService.update(id, req), "Updated"));
    }

    @DeleteMapping("/provinces/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_PROVINCE','DELETE')")
    @Operation(summary = "Delete province")
    @Audit(menu = "MASTER_GEO_PROVINCE", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteProvince(@PathVariable String id) {
        provinceService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }

    // Cities
    @GetMapping("/cities")
    @PreAuthorize("hasPermission('MASTER_GEO_CITY','READ')")
    @Operation(summary = "List cities")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> listCities(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(cityService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/cities/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_CITY','READ')")
    @Operation(summary = "Get city by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getCity(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(cityService.getById(id), "OK"));
    }

    @PostMapping("/cities")
    @PreAuthorize("hasPermission('MASTER_GEO_CITY','CREATE')")
    @Operation(summary = "Create city")
    @Audit(menu = "MASTER_GEO_CITY", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> createCity(@Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(cityService.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/cities/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_CITY','UPDATE')")
    @Operation(summary = "Update city")
    @Audit(menu = "MASTER_GEO_CITY", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> updateCity(@PathVariable String id, @Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(cityService.update(id, req), "Updated"));
    }

    @DeleteMapping("/cities/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_CITY','DELETE')")
    @Operation(summary = "Delete city")
    @Audit(menu = "MASTER_GEO_CITY", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteCity(@PathVariable String id) {
        cityService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }

    // Districts
    @GetMapping("/districts")
    @PreAuthorize("hasPermission('MASTER_GEO_DISTRICT','READ')")
    @Operation(summary = "List districts")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> listDistricts(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(districtService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/districts/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_DISTRICT','READ')")
    @Operation(summary = "Get district by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getDistrict(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(districtService.getById(id), "OK"));
    }

    @PostMapping("/districts")
    @PreAuthorize("hasPermission('MASTER_GEO_DISTRICT','CREATE')")
    @Operation(summary = "Create district")
    @Audit(menu = "MASTER_GEO_DISTRICT", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> createDistrict(@Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(districtService.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/districts/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_DISTRICT','UPDATE')")
    @Operation(summary = "Update district")
    @Audit(menu = "MASTER_GEO_DISTRICT", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> updateDistrict(@PathVariable String id, @Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(districtService.update(id, req), "Updated"));
    }

    @DeleteMapping("/districts/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_DISTRICT','DELETE')")
    @Operation(summary = "Delete district")
    @Audit(menu = "MASTER_GEO_DISTRICT", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteDistrict(@PathVariable String id) {
        districtService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }

    // Villages
    @GetMapping("/villages")
    @PreAuthorize("hasPermission('MASTER_GEO_VILLAGE','READ')")
    @Operation(summary = "List villages")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> listVillages(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(villageService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/villages/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_VILLAGE','READ')")
    @Operation(summary = "Get village by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getVillage(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(villageService.getById(id), "OK"));
    }

    @PostMapping("/villages")
    @PreAuthorize("hasPermission('MASTER_GEO_VILLAGE','CREATE')")
    @Operation(summary = "Create village")
    @Audit(menu = "MASTER_GEO_VILLAGE", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> createVillage(@Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(villageService.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/villages/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_VILLAGE','UPDATE')")
    @Operation(summary = "Update village")
    @Audit(menu = "MASTER_GEO_VILLAGE", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> updateVillage(@PathVariable String id, @Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(villageService.update(id, req), "Updated"));
    }

    @DeleteMapping("/villages/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_VILLAGE','DELETE')")
    @Operation(summary = "Delete village")
    @Audit(menu = "MASTER_GEO_VILLAGE", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteVillage(@PathVariable String id) {
        villageService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }

    // Zips
    @GetMapping("/zips")
    @PreAuthorize("hasPermission('MASTER_GEO_ZIP','READ')")
    @Operation(summary = "List zips")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> listZips(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(zipService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/zips/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_ZIP','READ')")
    @Operation(summary = "Get zip by id")
    public ResponseEntity<ApiResponse<MasterItemResponse>> getZip(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(zipService.getById(id), "OK"));
    }

    @PostMapping("/zips")
    @PreAuthorize("hasPermission('MASTER_GEO_ZIP','CREATE')")
    @Operation(summary = "Create zip")
    @Audit(menu = "MASTER_GEO_ZIP", action = "CREATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> createZip(@Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(zipService.create(req), "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/zips/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_ZIP','UPDATE')")
    @Operation(summary = "Update zip")
    @Audit(menu = "MASTER_GEO_ZIP", action = "UPDATE")
    public ResponseEntity<ApiResponse<MasterItemResponse>> updateZip(@PathVariable String id, @Valid @RequestBody MasterItemRequest req) {
        return responseService.toResponse(ApiResponse.success(zipService.update(id, req), "Updated"));
    }

    @DeleteMapping("/zips/{id}")
    @PreAuthorize("hasPermission('MASTER_GEO_ZIP','DELETE')")
    @Operation(summary = "Delete zip")
    @Audit(menu = "MASTER_GEO_ZIP", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteZip(@PathVariable String id) {
        zipService.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}


