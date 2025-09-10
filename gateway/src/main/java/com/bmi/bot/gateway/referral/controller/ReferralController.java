package com.bmi.bot.gateway.referral.controller;

import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/referrals")
@RequiredArgsConstructor
@Tag(name = "Referrals", description = "Manage referral codes")
public class ReferralController {

    private final ResponseService responseService;

    @GetMapping
    @Operation(summary = "List referral codes")
    @PreAuthorize("hasPermission('REFERRAL','VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> list() {
        return responseService.toResponse(responseService.success(Map.of(
            "items", List.of(),
            "page", Integer.valueOf(1),
            "pageSize", Integer.valueOf(20),
            "total", Integer.valueOf(0)
        ), "OK"));
    }

    @PostMapping
    @Operation(summary = "Create referral code")
    @PreAuthorize("hasPermission('REFERRAL','CREATE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(@RequestBody Map<String, Object> body) {
        String id = "ref-" + System.currentTimeMillis();
        return responseService.toResponse(responseService.success(Map.of("id", id), "Created"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get referral by id")
    @PreAuthorize("hasPermission('REFERRAL','VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id) {
        return responseService.toResponse(responseService.success(Map.of(
            "id", id,
            "code", "PL-AGENT-001",
            "quota", Integer.valueOf(1000),
            "isActive", Boolean.TRUE
        ), "OK"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update referral")
    @PreAuthorize("hasPermission('REFERRAL','UPDATE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(@PathVariable String id,
                                                                   @RequestBody Map<String, Object> body) {
        return responseService.toResponse(responseService.success(Map.of("success", Boolean.TRUE), "Updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete referral")
    @PreAuthorize("hasPermission('REFERRAL','DELETE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> delete(@PathVariable String id) {
        return responseService.toResponse(responseService.success(Map.of("success", Boolean.TRUE), "Deleted"));
    }
}


