package com.biomedilab.core.geo.controller;

import com.biomedilab.core.geo.dto.PostalCodeDto;
import com.biomedilab.core.geo.service.PostalCodeService;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/public/geo/postal-codes")
@RequiredArgsConstructor
@Tag(name = "Public Geo - Postal Codes", description = "Public endpoints for postal code lookup")
public class PublicPostalCodeController {

    private final PostalCodeService service;
    private final ResponseService responseService;

    @PermitAll
    @GetMapping
    @Operation(summary = "List postal codes (public)")
    public ResponseEntity<ApiResponse<Page<PostalCodeDto>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Public list postal codes");
        Page<PostalCodeDto> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @PermitAll
    @GetMapping("/{code}")
    @Operation(summary = "Get postal code by code (public)")
    public ResponseEntity<ApiResponse<PostalCodeDto>> get(@PathVariable String code) {
        log.info("Public get postal code: {}", code);
        return responseService.toResponse(ApiResponse.success(service.getByCode(code), "OK"));
    }
}




