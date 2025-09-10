package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.entity.FieldClassification;
import com.bmi.bot.core.application.service.FieldClassificationService;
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
@RequestMapping("/api/v1/fields-classification")
@RequiredArgsConstructor
@Tag(name = "Fields Classification", description = "Sensitive vs non-sensitive field classification per resource")
public class FieldClassificationController {

    private final FieldClassificationService service;
    private final ResponseService responseService;

    @GetMapping
    @Operation(summary = "List field classifications")
    @PreAuthorize("hasPermission('FIELD_CLASSIFICATION', 'READ')")
    public ResponseEntity<ApiResponse<Page<FieldClassification>>> list(@RequestParam(required = false) String resource,
                                                                       @RequestParam(required = false) String q,
                                                                       Pageable pageable) {
        Page<FieldClassification> page = service.list(resource, q, pageable);
        return responseService.toResponse(responseService.success(page, "Field classifications retrieved"));
    }

    @GetMapping("/resource/{resource}")
    @Operation(summary = "List active classifications by resource")
    @PreAuthorize("hasPermission('FIELD_CLASSIFICATION', 'READ')")
    public ResponseEntity<ApiResponse<List<FieldClassification>>> listByResource(@PathVariable String resource) {
        List<FieldClassification> list = service.listActiveByResource(resource);
        return responseService.toResponse(responseService.success(list, "Active classifications retrieved"));
    }

    @PostMapping
    @Operation(summary = "Create field classification")
    @PreAuthorize("hasPermission('FIELD_CLASSIFICATION', 'CREATE')")
    public ResponseEntity<ApiResponse<FieldClassification>> create(@Valid @RequestBody FieldClassification model) {
        FieldClassification created = service.create(model);
        return responseService.toResponse(responseService.success(created, "Field classification created"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update field classification")
    @PreAuthorize("hasPermission('FIELD_CLASSIFICATION', 'UPDATE')")
    public ResponseEntity<ApiResponse<FieldClassification>> update(@PathVariable String id, @Valid @RequestBody FieldClassification model) {
        FieldClassification updated = service.update(id, model);
        return responseService.toResponse(responseService.success(updated, "Field classification updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete field classification")
    @PreAuthorize("hasPermission('FIELD_CLASSIFICATION', 'DELETE')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        service.delete(id);
        return responseService.toResponse(responseService.success(null, "Field classification deleted"));
    }
}


