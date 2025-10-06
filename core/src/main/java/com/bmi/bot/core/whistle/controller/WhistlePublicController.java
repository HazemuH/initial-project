package com.bmi.bot.core.whistle.controller;

import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.service.WhistleFileService;
import com.bmi.bot.core.whistle.service.WhistleService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/public/whistle")
@RequiredArgsConstructor
@Tag(name = "Whistleblowing Public", description = "Public endpoint for whistleblowing submissions (captcha required)")
public class WhistlePublicController {

    private final WhistleService service;
    private final ResponseService responseService;
    private final WhistleFileService fileService;

    @PostMapping
    @Operation(summary = "Submit whistleblowing report (captcha protected)")
    public ResponseEntity<ApiResponse<WhistleReportResponse>> submit(@Valid @RequestBody WhistleReportPublicRequest request,
                                                                     HttpServletRequest http) {
        String remoteIp = http.getRemoteAddr();
        WhistleReportResponse resp = service.submit(request, remoteIp);
        return responseService.toResponse(ApiResponse.success(resp, "Submitted"), HttpStatus.CREATED);
    }

    @PostMapping(path = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload whistle attachment file (returns fileId)")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> upload(@RequestPart("file") MultipartFile file) {
        String fileId = fileService.upload(file);
        return responseService.toResponse(ApiResponse.success(java.util.Map.of("fileId", fileId), "Uploaded"));
    }
}
