package com.bmi.bot.gateway.notification.controller;

import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Send notifications (email)")
public class NotificationController {

    private final ResponseService responseService;

    @PostMapping("/email")
    @Operation(summary = "Send email notification")
    @PreAuthorize("hasPermission('NOTIFICATION','SEND')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendEmail(@RequestBody Map<String, Object> body) {
        return responseService.toResponse(responseService.success(Map.of("success", Boolean.TRUE), "Queued"));
    }
}


