package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}")
@RequiredArgsConstructor
@Tag(name = "Public Applications", description = "Public endpoints for customer application flows")
public class PublicApplicationController {

    private final ResponseService responseService;

    @GetMapping("/bootstrap")
    @Operation(summary = "Bootstrap configuration and schema for the given category/variant")
    public ResponseEntity<ApiResponse<PublicBootstrapResponse>> bootstrap(
            @PathVariable String categoryCode,
            @RequestParam(required = false) String variant) {
        // Placeholder minimal response; to be implemented with real composition
        PublicBootstrapResponse payload = new PublicBootstrapResponse();
        payload.setConfigVersion(categoryCode.toLowerCase() + "-bootstrap-1");
        return responseService.toResponse(ApiResponse.success(payload, "OK"));
    }
}


