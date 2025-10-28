package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.geo.dto.PostalCodeDto;
import com.bmi.bot.core.geo.service.GeoCascadeService;
import com.bmi.bot.core.geo.service.PostalCodeService;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.service.MasterAutodebitModeService;
import com.bmi.bot.core.master.service.MasterBankService;
import com.bmi.bot.core.master.service.MasterCreditLimitBandService;
import com.bmi.bot.core.master.service.MasterEducationService;
import com.bmi.bot.core.master.service.MasterEmergencyRelationService;
import com.bmi.bot.core.master.service.MasterEmploymentStatusService;
import com.bmi.bot.core.master.service.MasterHouseStatusService;
import com.bmi.bot.core.master.service.MasterIndustryService;
import com.bmi.bot.core.master.service.MasterJobService;
import com.bmi.bot.core.master.service.MasterJobTitleService;
import com.bmi.bot.core.master.service.MasterLoanPurposeService;
import com.bmi.bot.core.master.service.MasterLoanTenorService;
import com.bmi.bot.core.master.service.MasterMaritalStatusService;
import com.bmi.bot.core.master.service.MasterNationalityService;
import com.bmi.bot.core.master.service.MasterReligionService;
import com.bmi.bot.core.product.dto.ProductVariantResponse;
import com.bmi.bot.core.product.service.ProductVariantService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private final MasterHouseStatusService masterHouseStatusService;
    private final MasterEducationService masterEducationService;
    private final MasterMaritalStatusService masterMaritalStatusService;
    private final MasterJobService masterJobService;
    private final MasterEmploymentStatusService masterEmploymentStatusService;
    private final MasterJobTitleService masterJobTitleService;
    private final MasterIndustryService masterIndustryService;
    private final MasterEmergencyRelationService masterEmergencyRelationService;
    private final MasterLoanTenorService masterLoanTenorService;
    private final MasterLoanPurposeService masterLoanPurposeService;
    private final MasterBankService masterBankService;
    private final MasterAutodebitModeService masterAutodebitModeService;
    private final MasterCreditLimitBandService masterCreditLimitBandService;
    private final ProductVariantService productVariantService;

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

    @GetMapping("/house-statuses")
    @Operation(summary = "List house statuses (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> houseStatuses(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterHouseStatusService.list(criteria, pageable), "OK"));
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

    @GetMapping("/loan-tenors")
    @Operation(summary = "List loan tenors (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> loanTenors(@CriteriaParam Criteria criteria, Pageable pageable) {
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("months").ascending());
        return responseService.toResponse(ApiResponse.success(masterLoanTenorService.list(criteria, sorted), "OK"));
    }

    @GetMapping("/loan-purposes")
    @Operation(summary = "List loan purposes (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> loanPurposes(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterLoanPurposeService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/banks")
    @Operation(summary = "List banks (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> banks(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterBankService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/autodebit-modes")
    @Operation(summary = "List autodebit modes (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> autodebitModes(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterAutodebitModeService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/credit-limit-bands")
    @Operation(summary = "List credit limit bands (public)")
    public ResponseEntity<ApiResponse<Page<MasterItemResponse>>> creditLimitBands(@CriteriaParam Criteria criteria, Pageable pageable) {
        return responseService.toResponse(ApiResponse.success(masterCreditLimitBandService.list(criteria, pageable), "OK"));
    }

    @GetMapping("/product-variants")
    @Operation(summary = "List product variants (public)")
    public ResponseEntity<ApiResponse<Page<ProductVariantResponse>>> productVariants(@CriteriaParam Criteria criteria, Pageable pageable) {
        Page<ProductVariantResponse> page = productVariantService.list(criteria, pageable);
        Page<ProductVariantResponse> mapped = page.map(v -> {
            if (v.getCoverImageFileId() != null) {
                // point to preview endpoint that streams bytes
                String preview = "/media/" + v.getId() + "/cover/" + v.getCoverImageFileId() + "/preview";
                v.setCoverImageFileId(preview);
            }
            if (v.getBenefits() != null) {
                for (ProductVariantResponse.BenefitDto b : v.getBenefits()) {
                    if (b.getLogoFileId() != null) {
                        b.setLogoFileId("/media/" + v.getId() + "/benefits/logo/" + b.getLogoFileId() + "/preview");
                    }
                }
            }
            if (v.getCashbacks() != null) {
                for (ProductVariantResponse.CashbackDto c : v.getCashbacks()) {
                    if (c.getLogoFileId() != null) {
                        c.setLogoFileId("/media/" + v.getId() + "/cashbacks/logo/" + c.getLogoFileId() + "/preview");
                    }
                }
            }
            if (v.getFee() != null && v.getFee().getLogoFileId() != null) {
                v.getFee().setLogoFileId("/media/" + v.getId() + "/fee/logo/" + v.getFee().getLogoFileId() + "/preview");
            }
            return v;
        });
        return responseService.toResponse(ApiResponse.success(mapped, "OK"));
    }
}


