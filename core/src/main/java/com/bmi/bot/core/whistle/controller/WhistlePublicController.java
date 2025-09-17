package com.bmi.bot.core.whistle.controller;

import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.service.WhistleService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/whistle")
@RequiredArgsConstructor
@Tag(name = "Whistleblowing Public", description = "Public endpoint for whistleblowing submissions (captcha required)")
public class WhistlePublicController {

    private final WhistleService service;
    private final ResponseService responseService;

    @PostMapping
    @Operation(summary = "Submit whistleblowing report (captcha protected)")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> submit(@Valid @RequestBody WhistleReportPublicRequest request,
                                                                     HttpServletRequest http) {
        String remoteIp = http.getRemoteAddr();
        WhistleReportResponse resp = service.submit(request, remoteIp);
        return responseService.toResponse(ApiResponse.success(resp, "Submitted"), HttpStatus.CREATED);
    }
}
