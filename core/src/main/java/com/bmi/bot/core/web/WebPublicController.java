package com.bmi.bot.core.web;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.service.ApplicationService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/web")
@RequiredArgsConstructor
@Tag(name = "Public Web Endpoints", description = "Microsite endpoints for PL/CC/Whistle/Rewards")
public class WebPublicController {

    private final ApplicationService applicationService;
    private final ResponseService responseService;
    private final com.bmi.bot.core.application.service.SystemParamService systemParamService;
    private final com.bmi.bot.core.application.service.ProductService productService;
    private final com.bmi.bot.core.application.service.FieldMasterService fieldMasterService;
    private final com.bmi.bot.core.common.client.UtilityEmailClient emailClient;

    // Step 2: Presign uploads by productCode
    @PostMapping("/{productCode}/presign")
    @Operation(summary = "Step 2: Request presigned URLs for uploads (public)")
    public ResponseEntity<ApiResponse<Object>> presign(@PathVariable String productCode,
                                                                          @RequestBody PresignRequest body) {
        String base = systemParamService.getActive("system.web", "presign-base-url")
            .map(p -> p.getParamValue())
            .orElseGet(() -> System.getenv().getOrDefault("PRESIGN_BASE_URL", "https://object-store/presign/"));
        int ttl = systemParamService.getActive("system.web", "presign-ttl")
            .map(p -> Integer.parseInt(p.getParamValue()))
            .orElseGet(() -> Integer.parseInt(System.getenv().getOrDefault("PRESIGN_TTL", "300")));
        var items = (body != null && body.getFiles() != null ? body.getFiles() : List.<PresignRequest.FileItem>of())
            .stream()
            .map(f -> Map.of(
                "name", f.getName(),
                "key", f.getName(),
                "url", base + f.getName(),
                "method", "POST",
                "headers", Map.of(),
                "expiresIn", ttl
            )).toList();
        return responseService.toResponse(responseService.success(items, "OK"));
    }

    // Step 1: Get form definition by productCode
    @GetMapping("/{productCode}/form")
    @Operation(summary = "Step 1: Get form configuration by product code (public)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getForm(@PathVariable String productCode) {
        var product = productService.getProductByCode(productCode)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productCode));
        var fields = fieldMasterService.getFieldsByProduct(product.getId());
        // Group by step and section per agreement
        var steps = fields.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                f -> java.util.Objects.requireNonNullElse(f.getCustomerStepNumber(), 0),
                java.util.TreeMap::new,
                java.util.stream.Collectors.groupingBy(
                    f -> java.util.Objects.requireNonNullElse(f.getCustomerSection(), "general"),
                    java.util.LinkedHashMap::new,
                    java.util.stream.Collectors.toList()
                )
            ))
            .entrySet().stream()
            .map(e -> Map.of(
                "step", e.getKey(),
                "sections", e.getValue().entrySet().stream().map(se -> Map.of(
                    "name", se.getKey(),
                    "fields", se.getValue().stream().map(f -> {
                        java.util.Map<String, Object> m = new java.util.HashMap<>();
                        m.put("id", f.getId());
                        m.put("name", f.getFieldName());
                        m.put("type", String.valueOf(f.getFieldType()));
                        if (f.getFieldCategory() != null) m.put("category", f.getFieldCategory());
                        if (f.getDescription() != null) m.put("description", f.getDescription());
                        if (f.getIsMandatory() != null) m.put("mandatory", f.getIsMandatory());
                        if (f.getCustomerVisible() != null) m.put("visible", f.getCustomerVisible());
                        m.put("step", java.util.Objects.requireNonNullElse(f.getCustomerStepNumber(), 0));
                        m.put("section", java.util.Objects.requireNonNullElse(f.getCustomerSection(), "general"));
                        if (f.getFieldConfig() != null) m.put("field_config", f.getFieldConfig());
                        if (f.getDependencyRules() != null) m.put("dependency_rules", f.getDependencyRules());
                        return m;
                    }).toList()
                )).toList()
            )).toList();
        return responseService.toResponse(responseService.success(Map.of(
            "productId", product.getId(),
            "productCode", product.getCode(),
            "steps", steps
        ), "OK"));
    }

    private Map<String, Object> castToStringObjectMap(Map<?, ?> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            Object key = entry.getKey();
            if (key != null) {
                result.put(String.valueOf(key), entry.getValue());
            }
        }
        return result;
    }

    // Step 3: Single-shot apply (create + submit)
    @PostMapping("/{productCode}/applications/apply")
    @Operation(summary = "Step 3: Apply for product (create + submit in one call)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> apply(@PathVariable String productCode,
                                                                  @Valid @RequestBody ApplyRequest req) {
        var product = productService.getProductByCode(productCode)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productCode));
        // Validate required customer-visible fields are present
        List<FieldMaster> allFields = fieldMasterService.getFieldsByProduct(product.getId());
        Map<String, Object> provided = req.getFields() != null ? req.getFields() : Map.of();
        List<String> missing = allFields.stream()
            .filter(f -> Boolean.TRUE.equals(f.getIsMandatory()))
            .filter(f -> Boolean.TRUE.equals(f.getCustomerVisible()))
            .filter(f -> f.getFieldType() != null && !"FILE".equals(String.valueOf(f.getFieldType())))
            .filter(f -> {
                Object val = provided.get(f.getId());
                return val == null || (val instanceof String s && s.isBlank());
            })
            .map(FieldMaster::getId)
            .toList();
        if (!missing.isEmpty()) {
            return responseService.toResponse(ApiResponse.error("REQUIRED_FIELDS_MISSING: " + String.join(",", missing)));
        }
        Application application = new Application();
        Product p = new Product();
        p.setId(product.getId());
        p.setCode(product.getCode());
        application.setProduct(p);
        application.setApplicantId(req.getApplicantId());
        Application saved = applicationService.createApplication(application);
        if (req.getFields() != null && !req.getFields().isEmpty()) {
            applicationService.saveCustomerFields(saved.getId(), req.getFields());
        }
        Application submitted = applicationService.submitApplication(saved.getId());
        return responseService.toResponse(responseService.success(Map.of(
            "applicationId", submitted.getId(),
            "applicationNumber", submitted.getApplicationNumber(),
            "status", String.valueOf(submitted.getStatus())
        ), "Application submitted"));
    }

    // Step 4: Status check by productCode
    @PostMapping("/{productCode}/status")
    @Operation(summary = "Step 4: Check application status by application number and PII (public)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkStatus(@PathVariable String productCode,
                                                                        @RequestBody StatusRequest req) {
        var app = applicationService.getApplicationByNumber(req.getApplicationNumber())
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + req.getApplicationNumber()));
        Map<String, Object> resp = Map.of(
            "applicationNumber", app.getApplicationNumber(),
            "status", String.valueOf(app.getStatus()),
            "lastUpdate", app.getUpdatedAt()
        );
        return responseService.toResponse(responseService.success(resp, "OK"));
    }

    // Separate Journey: Whistleblowing (with CAPTCHA header check)
    @PostMapping("/whistle/reports")
    @Operation(summary = "Submit whistleblowing report (public, CAPTCHA)")
    public ResponseEntity<ApiResponse<Map<String, String>>> whistle(@RequestHeader(name = "X-Captcha-Token", required = false) String captcha,
                                                                    @Valid @RequestBody WhistleReportRequest req) {
        if (captcha == null || captcha.isBlank()) {
            return responseService.toResponse(ApiResponse.error("CAPTCHA_REQUIRED"));
        }
        // Persist to a queue/log in the future; for now return an ID
        String reportId = "w-" + System.currentTimeMillis();
        log.info("Whistle report submitted: {} by {}", reportId, req.getReporterEmail());
        // Send email to risk team
        String recipients = systemParamService.getActive("system.web", "whistle-email-to")
            .map(p -> p.getParamValue())
            .orElseGet(() -> System.getenv().getOrDefault("WHISTLE_EMAIL_TO", "risk@bankmayapada.co.id"));
        String[] to = recipients.split(",");
        emailClient.sendEmail(to, null, null, "New Whistle Report: " + req.getSubject(), "whistle-template", Map.of(
            "reportId", reportId,
            "reporterName", req.getReporterName(),
            "subject", req.getSubject()
        ));
        return responseService.toResponse(responseService.success(Map.of("id", reportId), "Whistle report submitted"));
    }

    // Separate Journey: Credit Card Rewards query
    @PostMapping("/rewards/query")
    @Operation(summary = "Query CC rewards (public)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> rewards(@Valid @RequestBody RewardsQueryRequest req) {
        // Placeholder; should read from ingested DW010 table
        Map<String, Object> data = Map.of(
            "available", Integer.valueOf(0),
            "expiring", Integer.valueOf(0),
            "expiryDate", "2099-12-31"
        );
        return responseService.toResponse(responseService.success(data, "OK"));
    }

    // Step 5: Revision flow (customer side)
    @PostMapping("/applications/{id}/revision/submit")
    @Operation(summary = "Step 5: Customer submit revision fields (public)")
    public ResponseEntity<ApiResponse<Void>> submitRevision(
            @PathVariable String id,
            @RequestBody Map<String, Object> fields) {
        applicationService.saveCustomerFields(id, fields);
        return responseService.toResponse(responseService.success(null, "Revision submitted"));
    }

    // Step 5a: Get list of fields requiring revision (with notes)
    @GetMapping("/applications/{id}/revision/fields")
    @Operation(summary = "Step 5a: List fields requiring revision with notes (public)")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRevisionFields(
            @PathVariable String id) {
        List<com.bmi.bot.core.application.entity.ApplicationFieldData> all = applicationService.getApplicationFieldData(id);
        List<Map<String, Object>> items = all.stream()
            .filter(fd -> fd.getFieldStatus() == com.bmi.bot.core.application.entity.ApplicationFieldData.FieldStatus.REQUIRES_REVISION
                || fd.getFieldStatus() == com.bmi.bot.core.application.entity.ApplicationFieldData.FieldStatus.REJECTED
                || fd.getFieldStatus() == com.bmi.bot.core.application.entity.ApplicationFieldData.FieldStatus.CUSTOMER_REVISION_PENDING)
            .map(fd -> {
                java.util.Map<String, Object> m = new java.util.HashMap<>();
                m.put("fieldId", fd.getFieldMaster().getId());
                m.put("name", fd.getFieldMaster().getFieldName());
                m.put("section", fd.getFieldMaster().getCustomerSection());
                m.put("step", fd.getFieldMaster().getCustomerStepNumber());
                m.put("status", String.valueOf(fd.getFieldStatus()));
                if (fd.getRevisionInstructions() != null) m.put("note", fd.getRevisionInstructions());
                if (fd.getRejectionReason() != null) m.put("reason", fd.getRejectionReason());
                m.put("currentValue", fd.getFieldValue());
                return m;
            })
            .toList();
        return responseService.toResponse(responseService.success(items, "OK"));
    }

    // Admin/system reminder/expire removed from public API by agreement

    // DTOs
    @Data
    public static class ApplyRequest {
        @NotBlank
        private String applicantId;
        private Map<String, Object> fields;
        private List<Map<String, Object>> attachments;
    }

    // Removed StartRequest (no draft/start in customer flow)
    @Data
    public static class PresignRequest {
        private List<FileItem> files;
        @Data
        public static class FileItem {
            private String name;
            private String contentType;
            private Long size;
        }
    }

    @Data
    public static class StatusRequest {
        @NotBlank
        private String applicationNumber;
        private String dateOfBirth;
        private String phoneLast4;
    }

    @Data
    @Builder
    public static class WhistleReportRequest {
        @NotBlank
        private String reporterName;
        @NotBlank
        @Email
        private String reporterEmail;
        @NotBlank
        private String subject;
        @NotBlank
        private String chronology;
        private String location;
        private Double amount;
        private List<String> evidenceKeys;
    }

    @Data
    public static class RewardsQueryRequest {
        @NotBlank
        private String phone;
        @NotBlank
        private String last4;
    }
}



