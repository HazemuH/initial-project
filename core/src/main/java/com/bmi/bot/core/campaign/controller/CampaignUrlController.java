package com.bmi.bot.core.campaign.controller;

import com.bmi.bot.core.campaign.dto.CampaignUrlRequest;
import com.bmi.bot.core.campaign.dto.CampaignUrlResponse;
import com.bmi.bot.core.campaign.service.CampaignUrlService;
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
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
@Tag(name = "Campaign URL", description = "Manage Campaign URLs with UTM parameters")
public class CampaignUrlController {

    private final CampaignUrlService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('CAMPAIGN','READ')")
    @Operation(summary = "List campaign URLs")
    public ResponseEntity<ApiResponse<Page<CampaignUrlResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        Page<CampaignUrlResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('CAMPAIGN','READ')")
    @Operation(summary = "Get campaign URL by id")
    public ResponseEntity<ApiResponse<CampaignUrlResponse>> getById(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('CAMPAIGN','CREATE')")
    @Operation(summary = "Create campaign URL")
    @Audit(menu = "CAMPAIGN", action = "CREATE")
    public ResponseEntity<ApiResponse<CampaignUrlResponse>> create(@Valid @RequestBody CampaignUrlRequest request) {
        CampaignUrlResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('CAMPAIGN','UPDATE')")
    @Operation(summary = "Update campaign URL")
    @Audit(menu = "CAMPAIGN", action = "UPDATE")
    public ResponseEntity<ApiResponse<CampaignUrlResponse>> update(@PathVariable String id, @Valid @RequestBody CampaignUrlRequest request) {
        CampaignUrlResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('CAMPAIGN','DELETE')")
    @Operation(summary = "Delete campaign URL")
    @Audit(menu = "CAMPAIGN", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }
}
