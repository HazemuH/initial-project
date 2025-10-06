package com.bmi.bot.core.publicapi.service.impl;

import com.bmi.bot.core.product.repository.ProductCategoryRepository;
import com.bmi.bot.core.product.repository.ProductEligibilityConfigRepository;
import com.bmi.bot.core.publicapi.dto.PublicApplicationStatusResponse;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitRequest;
import com.bmi.bot.core.publicapi.dto.PublicApplicationSubmitResponse;
import com.bmi.bot.core.publicapi.dto.PublicBootstrapResponse;
import com.bmi.bot.core.publicapi.dto.PublicCoverageResponse;
import com.bmi.bot.core.publicapi.dto.PublicRevisionRequest;
import com.bmi.bot.core.publicapi.repository.FormBootstrapTemplateRepository;
import com.bmi.bot.core.publicapi.repository.FormFieldRepository;
import com.bmi.bot.core.publicapi.repository.FormSchemaRepository;
import com.bmi.bot.core.publicapi.repository.FormStepRepository;
import com.bmi.bot.core.publicapi.service.PublicApplicationService;
import com.bmi.bot.core.publicapi.service.PublicFileStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublicApplicationServiceImpl implements PublicApplicationService {

    private final FormSchemaRepository formSchemaRepository;
    private final FormStepRepository formStepRepository;
    private final FormFieldRepository formFieldRepository;
    private final com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository customerApplicationRepository;
    private final com.bmi.bot.core.publicapi.repository.ApplicationTimelineRepository applicationTimelineRepository;
    private final com.bmi.bot.core.publicapi.repository.RevisionRequestRepository revisionRequestRepository;
    private final com.bmi.bot.core.publicapi.repository.RevisionItemRepository revisionItemRepository;
    private final PublicFileStorageService publicFileStorageService;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductEligibilityConfigRepository productEligibilityConfigRepository;
    private final FormBootstrapTemplateRepository formBootstrapTemplateRepository;
    private final ObjectMapper objectMapper;

    @Override
    public PublicBootstrapResponse bootstrap(String categoryCode) {
        var optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(categoryCode);
        if (optTpl.isPresent()) {
            var tpl = optTpl.get();
            try {
                // Map stored JSON into response DTO and enrich with version
                var node = objectMapper.readTree(tpl.getTemplateJson());
                var res = objectMapper.convertValue(node, PublicBootstrapResponse.class);
                if (res == null) {
                    res = new PublicBootstrapResponse();
                }
                res.setConfigVersion(tpl.getVersion());
                return res;
            } catch (Exception e) {
                var res = new PublicBootstrapResponse();
                res.setConfigVersion(tpl.getVersion());
                return res;
            }
        }
        // Fallback: return empty payload with version marker to avoid nulls
        var res = new PublicBootstrapResponse();
        res.setConfigVersion(categoryCode.toLowerCase() + "-default");
        return res;
    }

    @Override
    public PublicCoverageResponse coverage(String categoryCode, String postal) {
        PublicCoverageResponse r = new PublicCoverageResponse();
        r.setCovered(true);
        r.setAreaName("Area " + postal);
        return r;
    }

    @Override
    public PublicApplicationSubmitResponse submit(String categoryCode, PublicApplicationSubmitRequest request) {
        // Validate required fields based on template (if available)
        List<String> missing = validateAgainstTemplate(categoryCode, request);
        List<com.bmi.common.web.wrapper.ApiError> formatErrors = validateFormatsAgainstTemplate(categoryCode, request);
        if ((missing != null && !missing.isEmpty()) || (formatErrors != null && !formatErrors.isEmpty())) {
            List<com.bmi.common.web.wrapper.ApiError> errors = new java.util.ArrayList<>();
            if (missing != null && !missing.isEmpty()) {
                errors.addAll(missing.stream()
                    .map(p -> com.bmi.common.web.wrapper.ApiError.fieldError(p, com.bmi.common.error.CommonValidationErrorCode.REQUIRED.name(), "Field is required"))
                    .toList());
            }
            if (formatErrors != null && !formatErrors.isEmpty()) {
                errors.addAll(formatErrors);
            }
            throw new com.bmi.bot.core.common.exception.ValidationException("Validation failed", errors);
        }
        String appNo = categoryCode + "-" + UUID.randomUUID();
        var app = new com.bmi.bot.core.publicapi.entity.CustomerApplication();
        app.setApplicationNo(appNo);
        app.setCategoryCode(categoryCode);
        app.setStatus("NEED_CHECK");
        try {
            String json = objectMapper.writeValueAsString(request);
            app.setPayloadJson(json);
        } catch (Exception e) {
            app.setPayloadJson("{}");
        }
        customerApplicationRepository.save(app);
        var tl = new com.bmi.bot.core.publicapi.entity.ApplicationTimeline();
        tl.setApplication(app);
        tl.setStepKey("SUBMITTED");
        tl.setStatus("SUCCESS");
        tl.setMessage("Application submitted");
        tl.setCheckedAt(OffsetDateTime.now());
        applicationTimelineRepository.save(tl);
        return new PublicApplicationSubmitResponse(appNo, OffsetDateTime.now().toString());
    }

    private List<String> validateAgainstTemplate(String categoryCode, PublicApplicationSubmitRequest request) {
        try {
            var optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(categoryCode);
            if (optTpl.isEmpty()) return List.of();
            var root = objectMapper.readTree(optTpl.get().getTemplateJson());
            var submit = root.path("submit");
            var mapping = submit.path("payloadMapping");
            if (mapping.isMissingNode() || !mapping.isObject()) return List.of();

            Map<String, String> uiToApi = new HashMap<>();
            buildUiToApiMapping("", mapping, uiToApi);

            Set<String> requiredUi = new HashSet<>();
            var stepConfig = root.path("stepConfig");
            if (stepConfig.isObject()) {
                Iterator<String> it = stepConfig.fieldNames();
                while (it.hasNext()) {
                    String stepKey = it.next();
                    var stepNode = stepConfig.path(stepKey);
                    var widgets = stepNode.path("widgets");
                    if (widgets.isArray()) {
                        collectRequiredUiPaths("", widgets, requiredUi, objectMapper.valueToTree(request), uiToApi);
                    }
                }
            }

            // Also validate postFlow widgets (e.g., additional facilities, declarations)
            var postFlow = root.path("postFlow");
            if (postFlow.isArray()) {
                for (var section : postFlow) {
                    String sectionKey = section.path("key").asText("");
                    var widgets = section.path("widgets");
                    if (widgets.isArray()) {
                        collectRequiredUiPaths(sectionKey, widgets, requiredUi, objectMapper.valueToTree(request), uiToApi);
                    }
                }
            }

            // Map required UI paths -> API paths
            Set<String> requiredApi = new HashSet<>();
            for (String ui : requiredUi) {
                String api = findApiForUi(ui, uiToApi);
                if (api != null) requiredApi.add(api);
            }
            if (requiredApi.isEmpty()) return List.of();

            // Check presence in request
            com.fasterxml.jackson.databind.JsonNode reqNode = objectMapper.valueToTree(request);
            List<String> missing = new ArrayList<>();
            for (String apiPath : requiredApi) {
                if (!hasNonEmpty(reqNode, apiPath)) {
                    missing.add(apiPath);
                }
            }
            return missing;
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<com.bmi.common.web.wrapper.ApiError> validateFormatsAgainstTemplate(String categoryCode, PublicApplicationSubmitRequest request) {
        try {
            var optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(categoryCode);
            if (optTpl.isEmpty()) return List.of();
            var root = objectMapper.readTree(optTpl.get().getTemplateJson());
            var submit = root.path("submit");
            var mapping = submit.path("payloadMapping");
            if (mapping.isMissingNode() || !mapping.isObject()) return List.of();

            Map<String, String> uiToApi = new HashMap<>();
            buildUiToApiMapping("", mapping, uiToApi);

            com.fasterxml.jackson.databind.JsonNode reqNode = objectMapper.valueToTree(request);
            List<com.bmi.common.web.wrapper.ApiError> errors = new ArrayList<>();

            // helper to collect validations
            java.util.function.BiConsumer<String, com.fasterxml.jackson.databind.JsonNode> validateField = (uiPath, widget) -> {
                String apiPath = findApiForUi(uiPath, uiToApi);
                if (apiPath == null) return;

                // visibility
                String visibleIf = widget.path("visibleIf").asText(null);
                if (visibleIf != null && !visibleIf.isBlank()) {
                    if (!evaluateSimpleExpression(visibleIf, uiToApi, reqNode, prefixOf(uiPath))) return;
                }

                com.fasterxml.jackson.databind.JsonNode valNode = getByApiPath(reqNode, apiPath);
                if (valNode == null || valNode.isMissingNode() || valNode.isNull()) return; // required handled elsewhere

                var validation = widget.path("validation");
                if (validation != null && validation.isObject()) {
                    // regex
                    String regex = validation.path("regex").asText(null);
                    if (regex != null && !regex.isBlank() && valNode.isTextual()) {
                        try {
                            if (!java.util.regex.Pattern.compile(regex).matcher(valNode.asText("")) .matches()) {
                                String msg = buildFormatMessage(regex);
                                errors.add(com.bmi.common.web.wrapper.ApiError.fieldError(apiPath, com.bmi.common.error.CommonValidationErrorCode.FORMAT.name(), msg));
                            }
                        } catch (Exception ignore) { /* ignore invalid regex */ }
                    }
                    // minLength / maxLength
                    int minLength = validation.path("minLength").asInt(-1);
                    int maxLength = validation.path("maxLength").asInt(-1);
                    if (valNode.isTextual()) {
                        int len = valNode.asText("").length();
                        if (minLength >= 0 && len < minLength) {
                            errors.add(com.bmi.common.web.wrapper.ApiError.fieldError(apiPath, com.bmi.common.error.CommonValidationErrorCode.MIN_LENGTH.name(), "Minimum length is " + minLength));
                        }
                        if (maxLength >= 0 && len > maxLength) {
                            errors.add(com.bmi.common.web.wrapper.ApiError.fieldError(apiPath, com.bmi.common.error.CommonValidationErrorCode.MAX_LENGTH.name(), "Maximum length is " + maxLength));
                        }
                    }
                    // min / max for numeric
                    if (valNode.isNumber()) {
                        if (validation.has("min")) {
                            double min = validation.path("min").asDouble();
                            if (valNode.asDouble() < min) {
                                errors.add(com.bmi.common.web.wrapper.ApiError.fieldError(apiPath, com.bmi.common.error.CommonValidationErrorCode.MIN.name(), "Minimum value is " + min));
                            }
                        }
                        if (validation.has("max")) {
                            double max = validation.path("max").asDouble();
                            if (valNode.asDouble() > max) {
                                errors.add(com.bmi.common.web.wrapper.ApiError.fieldError(apiPath, com.bmi.common.error.CommonValidationErrorCode.MAX.name(), "Maximum value is " + max));
                            }
                        }
                    }
                }
            };

            // traverse stepConfig and postFlow to validate widgets
            java.util.function.BiConsumer<String, com.fasterxml.jackson.databind.JsonNode> traverse = new java.util.function.BiConsumer<>() {
                @Override
                public void accept(String uiPrefix, com.fasterxml.jackson.databind.JsonNode widgets) {
                    for (var w : widgets) {
                        String key = w.path("key").asText("");
                        if (key.isEmpty()) continue;
                        String type = w.path("widget").asText("");
                        String uiPath = uiPrefix.isEmpty() ? key : uiPrefix + "." + key;

                        if ("Group".equals(type)) {
                            var children = w.path("children");
                            if (children.isArray()) this.accept(uiPath, children);
                        } else {
                            validateField.accept(uiPath, w);
                        }
                    }
                }
            };

            var stepConfig = root.path("stepConfig");
            if (stepConfig.isObject()) {
                Iterator<String> it = stepConfig.fieldNames();
                while (it.hasNext()) {
                    String stepKey = it.next();
                    var widgets = stepConfig.path(stepKey).path("widgets");
                    if (widgets.isArray()) traverse.accept("", widgets);
                }
            }
            var postFlow = root.path("postFlow");
            if (postFlow.isArray()) {
                for (var section : postFlow) {
                    String sectionKey = section.path("key").asText("");
                    var widgets = section.path("widgets");
                    if (widgets.isArray()) traverse.accept(sectionKey, widgets);
                }
            }

            return errors;
        } catch (Exception e) {
            return List.of();
        }
    }

    private String prefixOf(String uiPath) {
        int idx = uiPath.lastIndexOf('.');
        return idx > 0 ? uiPath.substring(0, idx) : "";
    }

    private String buildFormatMessage(String regex) {
        // common known patterns → friendly message
        if ("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".equals(regex)) {
            return "Expected a valid email address (e.g., name@example.com)";
        }
        if ("^\\+?\\d{9,15}$".equals(regex)) {
            return "Expected digits (9-15), optional leading +";
        }
        if ("^\\d{5,18}$".equals(regex)) {
            return "Expected digits only (5-18)";
        }
        if ("^\\d{8,20}$".equals(regex)) {
            return "Expected digits only (8-20)";
        }
        if ("^\\d{16}$".equals(regex)) {
            return "Expected exactly 16 digits";
        }
        if ("^\\d{15}$".equals(regex)) {
            return "Expected exactly 15 digits";
        }
        if (regex.startsWith("^[A-Za-z") && regex.contains("-]{1,80}")) {
            return "Letters, spaces, apostrophes, dot and hyphen (1-80)";
        }
        if (regex.startsWith("^[A-Za-z") && regex.contains("-]{0,80}")) {
            return "Letters, spaces, apostrophes, dot and hyphen (up to 80)";
        }
        // fallback: echo regex for debugging readability
        return "Invalid format (expected to match: " + regex + ")";
    }

    private void buildUiToApiMapping(String apiPrefix, com.fasterxml.jackson.databind.JsonNode node, Map<String, String> uiToApi) {
        node.fields().forEachRemaining(entry -> {
            String key = entry.getKey();
            var val = entry.getValue();
            if (key.endsWith("@when")) return; // skip conditional
            String apiPath = apiPrefix.isEmpty() ? key : apiPrefix + "." + key;
            if (val.isTextual()) {
                uiToApi.put(val.asText(), apiPath);
            } else if (val.isObject()) {
                buildUiToApiMapping(apiPath, val, uiToApi);
            }
        });
    }

    private void collectRequiredUiPaths(String prefix, com.fasterxml.jackson.databind.JsonNode widgets, Set<String> requiredUi,
                                        com.fasterxml.jackson.databind.JsonNode requestNode, Map<String, String> uiToApi) {
        for (var w : widgets) {
            String key = w.path("key").asText(null);
            if (key == null || key.isEmpty()) continue;
            String type = w.path("widget").asText("");
            String path = prefix.isEmpty() ? key : prefix + "." + key;

            // Evaluate visibility condition if present
            String visibleIf = w.path("visibleIf").asText(null);
            if (visibleIf != null && !visibleIf.isBlank()) {
                if (!evaluateSimpleExpression(visibleIf, uiToApi, requestNode, prefix)) {
                    // not visible => skip this subtree entirely
                    continue;
                }
            }

            boolean isRequired = w.path("required").asBoolean(false) || w.has("requiredRule");
            if (isRequired && ("Select".equals(type) || "SearchSelect".equals(type) || "Text".equals(type) || "Email".equals(type)
                    || "Phone".equals(type) || "Currency".equals(type) || "Number".equals(type) || "Textarea".equals(type)
                    || "RadioGroup".equals(type) || "Date".equals(type) || "Checkbox".equals(type))) {
                requiredUi.add(path);
            }
            var children = w.path("children");
            if (children.isArray()) {
                collectRequiredUiPaths(path, children, requiredUi, requestNode, uiToApi);
            }
        }
    }

    private boolean evaluateSimpleExpression(String expr, Map<String, String> uiToApi, com.fasterxml.jackson.databind.JsonNode requestNode, String currentPrefix) {
        try {
            String op = expr.contains("!=") ? "!=" : (expr.contains("==") ? "==" : null);
            if (op == null) return true; // unsupported -> treat as visible
            String[] parts = expr.split(op);
            if (parts.length != 2) return true;
            String left = parts[0].trim();
            String rightRaw = parts[1].trim();
            // strip quotes if any
            String right = rightRaw.replaceAll("^['\"]|['\"]$", "");

            // map left UI key to API path
            String apiPath = uiToApi.get(left);
            if (apiPath == null && currentPrefix != null && !currentPrefix.isBlank()) {
                apiPath = uiToApi.get(currentPrefix + "." + left);
            }
            if (apiPath == null) {
                apiPath = left;
            }
            com.fasterxml.jackson.databind.JsonNode node = getByApiPath(requestNode, apiPath);
            String actual = node != null && !node.isMissingNode() && !node.isNull() ? node.asText(null) : null;

            if ("==".equals(op)) {
                if ("true".equalsIgnoreCase(right) || "false".equalsIgnoreCase(right)) {
                    boolean expected = Boolean.parseBoolean(right);
                    return actual != null && Boolean.parseBoolean(actual) == expected;
                }
                return right.equals(actual);
            } else {
                if ("true".equalsIgnoreCase(right) || "false".equalsIgnoreCase(right)) {
                    boolean expected = Boolean.parseBoolean(right);
                    return !(actual != null && Boolean.parseBoolean(actual) == expected);
                }
                return actual == null || !right.equals(actual);
            }
        } catch (Exception e) {
            return true; // fail open on visibility
        }
    }

    private com.fasterxml.jackson.databind.JsonNode getByApiPath(com.fasterxml.jackson.databind.JsonNode root, String apiPath) {
        String[] parts = apiPath.split("\\.");
        com.fasterxml.jackson.databind.JsonNode cursor = root;
        for (String p : parts) {
            if (cursor == null) return com.fasterxml.jackson.databind.node.NullNode.getInstance();
            cursor = cursor.path(p);
        }
        return cursor;
    }

    private String findApiForUi(String uiPath, Map<String, String> uiToApi) {
        if (uiToApi.containsKey(uiPath)) return uiToApi.get(uiPath);
        // sometimes UI may include group prefixes that are not in mapping; try suffix match
        for (Map.Entry<String, String> e : uiToApi.entrySet()) {
            if (uiPath.equals(e.getKey())) return e.getValue();
        }
        return null;
    }

    private boolean hasNonEmpty(com.fasterxml.jackson.databind.JsonNode root, String apiPath) {
        String[] parts = apiPath.split("\\.");
        com.fasterxml.jackson.databind.JsonNode cursor = root;
        for (String p : parts) {
            if (cursor == null) return false;
            cursor = cursor.path(p);
        }
        if (cursor == null || cursor.isMissingNode() || cursor.isNull()) return false;
        if (cursor.isTextual()) return !cursor.asText("").isBlank();
        if (cursor.isArray()) return cursor.size() > 0;
        if (cursor.isObject()) return cursor.size() > 0;
        if (cursor.isNumber() || cursor.isBoolean()) return true;
        return false;
    }

    @Override
    public PublicApplicationStatusResponse status(String categoryCode, String applicationNo) {
        var s = new PublicApplicationStatusResponse();
        var app = customerApplicationRepository.findByApplicationNo(applicationNo).orElse(null);
        if (app == null) {
            s.setStatus("NOT_FOUND");
            s.setLastUpdateUtc(OffsetDateTime.now().toString());
            return s;
        }
        s.setStatus(app.getStatus());
        var items = applicationTimelineRepository.findByApplicationOrderByCheckedAtAsc(app);
        if (items != null && !items.isEmpty()) {
            var list = items.stream().map(t -> {
                var ti = new PublicApplicationStatusResponse.TimelineItem();
                ti.setStepKey(t.getStepKey());
                ti.setStatus(t.getStatus());
                ti.setMessage(t.getMessage());
                ti.setCheckedAtUtc(t.getCheckedAt() != null ? t.getCheckedAt().toString() : null);
                return ti;
            }).toList();
            s.setTimeline(list);
            s.setLastUpdateUtc(items.get(items.size()-1).getCheckedAt() != null ? items.get(items.size()-1).getCheckedAt().toString() : OffsetDateTime.now().toString());
        } else {
            s.setLastUpdateUtc(OffsetDateTime.now().toString());
        }
        return s;
    }

    @Override
    public PublicApplicationStatusResponse.RevisionInfo getRevision(String categoryCode, String applicationNo) {
        var app = customerApplicationRepository.findByApplicationNo(applicationNo).orElse(null);
        if (app == null) return null;
        var rr = revisionRequestRepository.findFirstByApplicationOrderByCreatedAtDesc(app).orElse(null);
        if (rr == null) return null;
        var info = new PublicApplicationStatusResponse.RevisionInfo();
        info.setDueDateUtc(rr.getDueDate() != null ? rr.getDueDate().toString() : null);
        var items = revisionItemRepository.findByRevision(rr);
        if (items != null) {
            var list = items.stream().map(it -> {
                var x = new PublicApplicationStatusResponse.RevisionItem();
                x.setKind(it.getKind());
                x.setKey(it.getKey());
                x.setReason(it.getReason());
                x.setRequired(Boolean.TRUE.equals(it.getRequired()));
                return x;
            }).toList();
            info.setItems(list);
        }
        return info;
    }

    @Override
    public boolean submitRevision(String categoryCode, String applicationNo, PublicRevisionRequest request) {
        var app = customerApplicationRepository.findByApplicationNo(applicationNo).orElse(null);
        if (app == null) return false;
        try {
            com.fasterxml.jackson.databind.node.ObjectNode node = (com.fasterxml.jackson.databind.node.ObjectNode) objectMapper.readTree(app.getPayloadJson());
            if (request.getItems() != null) {
                for (var it : request.getItems()) {
                    if ("DOC".equalsIgnoreCase(it.getKind())) {
                        // documents.<docType> = fileId
                        com.fasterxml.jackson.databind.node.ObjectNode documents = node.with("documents");
                        documents.put(it.getKey(), it.getFileId());
                    } else {
                        // FIELD: set by dot path (e.g., personal.fullName)
                        String[] parts = it.getKey().split("\\.");
                        com.fasterxml.jackson.databind.node.ObjectNode cursor = node;
                        for (int i = 0; i < parts.length - 1; i++) {
                            cursor = cursor.with(parts[i]);
                        }
                        var last = parts[parts.length - 1];
                        com.fasterxml.jackson.databind.JsonNode value = objectMapper.valueToTree(it.getValue());
                        cursor.set(last, value);
                    }
                }
            }
            app.setPayloadJson(objectMapper.writeValueAsString(node));
            customerApplicationRepository.save(app);
            var tl = new com.bmi.bot.core.publicapi.entity.ApplicationTimeline();
            tl.setApplication(app);
            tl.setStepKey("REVISION_SUBMITTED");
            tl.setStatus("SUCCESS");
            tl.setMessage("Customer submitted revision");
            tl.setCheckedAt(OffsetDateTime.now());
            applicationTimelineRepository.save(tl);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String storeFile(String categoryCode, String docType, org.springframework.web.multipart.MultipartFile file) {
        String normalized = docType == null ? null : docType.trim().toLowerCase(java.util.Locale.ROOT);
        java.util.Set<String> allowedLower = java.util.Set.of("ktp", "selfie", "signature", "bankstatement", "npwp", "payslip");
        if (normalized == null || !allowedLower.contains(normalized)) {
            throw new com.bmi.bot.core.common.exception.ValidationException(
                "Validation failed",
                java.util.List.of(com.bmi.common.web.wrapper.ApiError.fieldError(
                    "docType",
                    com.bmi.common.error.CommonErrorCode.INVALID_INPUT.name(),
                    "Unsupported docType; allowed: ktp,selfie,signature,bankStatement,npwp,payslip"))
            );
        }
        String canonical = "bankstatement".equals(normalized) ? "bankStatement" : normalized;
        return publicFileStorageService.store(file, categoryCode, canonical);
    }
}


