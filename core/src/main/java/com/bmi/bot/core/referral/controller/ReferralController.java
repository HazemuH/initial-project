package com.bmi.bot.core.referral.controller;

import com.bmi.bot.core.referral.dto.ReferralRequest;
import com.bmi.bot.core.referral.dto.ReferralResponse;
import com.bmi.bot.core.referral.service.ReferralService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/referrals")
@RequiredArgsConstructor
@Tag(name = "Referral", description = "Manage referral codes")
public class ReferralController {

    private final ReferralService service;
    private final ResponseService responseService;

    @GetMapping
    @PreAuthorize("hasPermission('REFERRAL','READ')")
    @Operation(summary = "List referrals")
    public ResponseEntity<ApiResponse<Page<ReferralResponse>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
        Page<ReferralResponse> page = service.list(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(page, "OK"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('REFERRAL','READ')")
    @Operation(summary = "Get referral by id")
    public ResponseEntity<ApiResponse<ReferralResponse>> getById(@PathVariable String id) {
        return responseService.toResponse(ApiResponse.success(service.getById(id), "OK"));
    }

    @PostMapping
    @PreAuthorize("hasPermission('REFERRAL','CREATE')")
    @Operation(summary = "Create referral")
    @Audit(menu = "REFERRAL", action = "CREATE")
    public ResponseEntity<ApiResponse<ReferralResponse>> create(@Valid @RequestBody ReferralRequest request) {
        ReferralResponse resp = service.create(request);
        return responseService.toResponse(ApiResponse.success(resp, "Created"), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('REFERRAL','UPDATE')")
    @Operation(summary = "Update referral")
    @Audit(menu = "REFERRAL", action = "UPDATE")
    public ResponseEntity<ApiResponse<ReferralResponse>> update(@PathVariable String id, @Valid @RequestBody ReferralRequest request) {
        ReferralResponse resp = service.update(id, request);
        return responseService.toResponse(ApiResponse.success(resp, "Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('REFERRAL','DELETE')")
    @Operation(summary = "Delete referral")
    @Audit(menu = "REFERRAL", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(ApiResponse.success(null, "Deleted"), HttpStatus.NO_CONTENT);
    }

    @GetMapping("/generate-code")
    @PreAuthorize("hasPermission('REFERRAL','CREATE')")
    @Operation(summary = "Generate referral code preview")
    public ResponseEntity<ApiResponse<String>> generateCode(@RequestParam(defaultValue = "ABC") String prefix,
                                                            @RequestParam(defaultValue = "5") int length) {
        String code = service.generateCode(prefix, length);
        return responseService.toResponse(ApiResponse.success(code, "OK"));
    }
}
