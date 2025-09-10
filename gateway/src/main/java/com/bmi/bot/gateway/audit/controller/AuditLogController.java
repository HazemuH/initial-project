package com.bmi.bot.gateway.audit.controller;

import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/audit/logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "View and export audit logs")
public class AuditLogController {

    private final ResponseService responseService;

    @GetMapping
    @Operation(summary = "List audit logs")
    @PreAuthorize("hasPermission('AUDIT','VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> list(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "20") int pageSize) {
        return responseService.toResponse(responseService.success(Map.of(
            "items", List.of(),
            "page", Integer.valueOf(page),
            "pageSize", Integer.valueOf(pageSize),
            "total", Integer.valueOf(0)
        ), "OK"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get audit log by id")
    @PreAuthorize("hasPermission('AUDIT','VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id) {
        return responseService.toResponse(responseService.success(Map.of(
            "id", id,
            "actor", "john.doe",
            "action", "APPROVE",
            "entityType", "APPLICATION",
            "entityId", "app_01",
            "ip", "127.0.0.1"
        ), "OK"));
    }

    @GetMapping("/export")
    @Operation(summary = "Export audit logs (CSV)")
    @PreAuthorize("hasPermission('AUDIT','VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> export(
            @RequestParam String from, @RequestParam String to) {
        return responseService.toResponse(responseService.success(Map.of(
            "downloadUrl", "/downloads/audit.csv"
        ), "OK"));
    }
}


