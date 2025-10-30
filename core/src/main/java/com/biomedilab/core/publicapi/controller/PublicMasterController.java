package com.biomedilab.core.publicapi.controller;

import com.biomedilab.core.geo.dto.PostalCodeDto;
import com.biomedilab.core.geo.service.GeoCascadeService;
import com.biomedilab.core.geo.service.PostalCodeService;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.service.MasterBankService;
import com.biomedilab.core.master.service.MasterEducationService;
import com.biomedilab.core.master.service.MasterEmergencyRelationService;
import com.biomedilab.core.master.service.MasterEmploymentStatusService;
import com.biomedilab.core.master.service.MasterIndustryService;
import com.biomedilab.core.master.service.MasterJobService;
import com.biomedilab.core.master.service.MasterJobTitleService;
import com.biomedilab.core.master.service.MasterMaritalStatusService;
import com.biomedilab.core.master.service.MasterNationalityService;
import com.biomedilab.core.master.service.MasterReligionService;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/public/master")
@RequiredArgsConstructor
@Tag(name = "Public Masters", description = "Public endpoints for fetching master lists for microsite")
public class PublicMasterController {

    private final ResponseService responseService;
    private final MasterReligionService masterReligionService;
    private final MasterNationalityService masterNationalityService;
    private final PostalCodeService postalCodeService;
    private final GeoCascadeService geoCascadeService;
    private final MasterEducationService masterEducationService;
    private final MasterMaritalStatusService masterMaritalStatusService;
    private final MasterJobService masterJobService;
    private final MasterEmploymentStatusService masterEmploymentStatusService;
    private final MasterJobTitleService masterJobTitleService;
    private final MasterIndustryService masterIndustryService;
    private final MasterEmergencyRelationService masterEmergencyRelationService;
    private final MasterBankService masterBankService;

    // Explicit endpoints per table (referral-style):
    @GetMapping("/religions")
    @Operation(summary = "List religions (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> religions(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterReligionService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/countries")
    @Operation(summary = "List nationalities (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> nationalities(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterNationalityService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/postal-codes")
    @Operation(summary = "List postal codes (public)")
    public ResponseEntity<ApiResponse<Page<PostalCodeDto>>> zips(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(postalCodeService.list(criteria, pageable), "OK"));
    }

    // Cascading GEO endpoints
    @GetMapping("/provinces")
    @Operation(summary = "List provinces (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> provinces(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(geoCascadeService.provinces(criteria, pageable), "OK"));
    }

    @GetMapping("/cities")
    @Operation(summary = "List cities by province (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> cities(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(geoCascadeService.cities(criteria, pageable), "OK"));
    }

    @GetMapping("/districts")
    @Operation(summary = "List districts by city (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> districts(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(geoCascadeService.districts(criteria, pageable), "OK"));
    }

    @GetMapping("/villages")
    @Operation(summary = "List villages by district (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> villages(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(geoCascadeService.villages(criteria, pageable), "OK"));
    }

    @GetMapping("/educations")
    @Operation(summary = "List educations (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> educations(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterEducationService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/marital-statuses")
    @Operation(summary = "List marital statuses (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> maritalStatuses(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterMaritalStatusService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/jobs")
    @Operation(summary = "List occupations (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> jobs(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterJobService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/employment-statuses")
    @Operation(summary = "List employment statuses (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> employmentStatuses(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterEmploymentStatusService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/job-titles")
    @Operation(summary = "List position ranks/job titles (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> jobTitles(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterJobTitleService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/industries")
    @Operation(summary = "List industries (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> industries(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterIndustryService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/relationships")
    @Operation(summary = "List relationships (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> relationships(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterEmergencyRelationService.list(criteria, pageable), "OK"));
    }


    @GetMapping("/banks")
    @Operation(summary = "List banks (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> banks(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterBankService.list(criteria, pageable), "OK"));
    }
}


