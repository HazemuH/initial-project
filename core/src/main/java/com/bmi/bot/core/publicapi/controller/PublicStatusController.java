package com.bmi.bot.core.publicapi.controller;

import com.bmi.bot.core.publicapi.dto.StatusCheckRequest;
import com.bmi.bot.core.publicapi.dto.StatusOtpSendRequest;
import com.bmi.bot.core.publicapi.dto.StatusResponse;
import com.bmi.bot.core.publicapi.service.PublicStatusService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/{categoryCode}")
@RequiredArgsConstructor
@Tag(name = "Public Status", description = "Public endpoints for PL/CC status check")
@Slf4j
public class PublicStatusController {

    private final ResponseService responseService;
    private final PublicStatusService publicStatusService;

    @PostMapping("/status/otp")
    @Operation(summary = "Send OTP to email to check status")
    public ResponseEntity<ApiResponse<Void>> sendOtp(
            @PathVariable String categoryCode,
            @Valid @RequestBody StatusOtpSendRequest request,
            HttpServletRequest httpRequest,
            @RequestHeader(value = "X-Captcha-Token", required = false) String captchaToken) {
        String clientIp = httpRequest.getRemoteAddr();
        if (log.isInfoEnabled()) {
            log.info("PublicStatusController.sendOtp start categoryCode={}, appNo={}, email={}, ip={}",
                    categoryCode, safe(request.getApplicationNumber()), safeEmail(request.getEmail()), clientIp);
        }
        publicStatusService.sendOtp(categoryCode, request, clientIp);
        if (log.isInfoEnabled()) {
            log.info("PublicStatusController.sendOtp done categoryCode={}, appNo={}, email={}",
                    categoryCode, safe(request.getApplicationNumber()), safeEmail(request.getEmail()));
        }
        return responseService.toResponse(ApiResponse.success((Void) null, "OTP sent"));
    }

    @PostMapping("/status")
    @Operation(summary = "Verify OTP and get application status")
    public ResponseEntity<ApiResponse<StatusResponse>> checkStatus(
            @PathVariable String categoryCode,
            @Valid @RequestBody StatusCheckRequest request) {
        if (log.isInfoEnabled()) {
            log.info("PublicStatusController.checkStatus start categoryCode={}, appNo={}, email={}",
                    categoryCode, safe(request.getApplicationNumber()), safeEmail(request.getEmail()));
        }
        StatusResponse data = publicStatusService.checkStatus(categoryCode, request);
        if (log.isInfoEnabled()) {
            log.info("PublicStatusController.checkStatus done categoryCode={}, appNo={}, status={}",
                    categoryCode, safe(request.getApplicationNumber()), data.getCustomerStatus());
        }
        return responseService.toResponse(ApiResponse.success(data, "OK"));
    }

    private String safe(String v) { return v == null ? null : v.trim(); }
    private String safeEmail(String v) { return v == null ? null : v.trim().toLowerCase(); }
}


