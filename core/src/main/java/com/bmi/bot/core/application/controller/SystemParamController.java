package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.entity.SystemParam;
import com.bmi.bot.core.application.service.SystemParamService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/system-params")
@RequiredArgsConstructor
@Tag(name = "System Parameters", description = "CRUD for system parameters configurable via BOT UI")
public class SystemParamController {

    private final SystemParamService service;
    private final ResponseService responseService;

    @GetMapping
    @Operation(summary = "List system parameters")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'READ')")
    public ResponseEntity<ApiResponse<Page<SystemParam>>> list(@RequestParam(required = false) String groupKey,
                                                               @RequestParam(required = false) String q,
                                                               Pageable pageable) {
        Page<SystemParam> page = service.list(groupKey, q, pageable);
        return responseService.toResponse(responseService.success(page, "System parameters retrieved"));
    }

    @GetMapping("/group/{groupKey}")
    @Operation(summary = "List active parameters by group")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'READ')")
    public ResponseEntity<ApiResponse<List<SystemParam>>> listByGroup(@PathVariable String groupKey) {
        List<SystemParam> list = service.listByGroup(groupKey);
        return responseService.toResponse(responseService.success(list, "Active parameters retrieved"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get system parameter by id")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'READ')")
    public ResponseEntity<ApiResponse<SystemParam>> get(@PathVariable String id) {
        SystemParam param = service.get(id).orElseThrow(() -> new IllegalArgumentException("Parameter not found"));
        return responseService.toResponse(responseService.success(param, "System parameter retrieved"));
    }

    @PostMapping
    @Operation(summary = "Create system parameter")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'CREATE')")
    public ResponseEntity<ApiResponse<SystemParam>> create(@Valid @RequestBody SystemParam param) {
        SystemParam created = service.create(param);
        return responseService.toResponse(responseService.success(created, "System parameter created"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update system parameter")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'UPDATE')")
    public ResponseEntity<ApiResponse<SystemParam>> update(@PathVariable String id, @Valid @RequestBody SystemParam param) {
        SystemParam updated = service.update(id, param);
        return responseService.toResponse(responseService.success(updated, "System parameter updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete system parameter")
    @PreAuthorize("hasPermission('SYSTEM_PARAM', 'DELETE')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(responseService.success(null, "System parameter deleted"));
    }
}


