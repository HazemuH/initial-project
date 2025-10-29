package com.bmi.bot.core.admin.application.service.impl;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.AdminEditsRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionOutcomeDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.FieldReviewItem;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.RevisionRequestDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.SaveReviewRequest;
import com.bmi.bot.core.admin.application.entity.ApplicationEditHistory;
import com.bmi.bot.core.admin.application.entity.ApplicationReviewState;
import com.bmi.bot.core.admin.application.repository.ApplicationEditHistoryRepository;
import com.bmi.bot.core.admin.application.repository.ApplicationReviewStateRepository;
import com.bmi.bot.core.admin.application.service.ApplicationAdminService;
import com.bmi.bot.core.admin.application.service.SupervisorService;
import com.bmi.bot.core.common.client.UtilityEmailClient;
import com.bmi.bot.core.publicapi.entity.ApplicationStatus;
import com.bmi.bot.core.publicapi.entity.ApplicationTimeline;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.publicapi.entity.FormBootstrapTemplate;
import com.bmi.bot.core.publicapi.entity.RevisionItem;
import com.bmi.bot.core.publicapi.entity.RevisionRequest;
import com.bmi.bot.core.publicapi.repository.ApplicationTimelineRepository;
import com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository;
import com.bmi.bot.core.publicapi.repository.FormBootstrapTemplateRepository;
import com.bmi.bot.core.publicapi.repository.RevisionItemRepository;
import com.bmi.bot.core.publicapi.repository.RevisionRequestRepository;
import com.bmi.bot.core.publicapi.specification.CustomerApplicationSpecificationBuilder;
import com.bmi.bot.core.systemparam.service.SystemParameterService;
import com.bmi.bot.core.validation.ValidationCoordinatorService;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationAdminServiceImpl implements ApplicationAdminService {

    private final CustomerApplicationRepository applicationRepository;
    private final ApplicationTimelineRepository timelineRepository;
    private final RevisionRequestRepository revisionRequestRepository;
    private final RevisionItemRepository revisionItemRepository;
    private final CustomerApplicationSpecificationBuilder specBuilder;
    private final ApplicationReviewStateRepository reviewStateRepository;
    private final ApplicationEditHistoryRepository editHistoryRepository;
    private final FormBootstrapTemplateRepository formBootstrapTemplateRepository;
    private final ObjectMapper objectMapper;
    private final SupervisorService supervisorService;
    private final ValidationCoordinatorService validationCoordinatorService;
    private final SystemParameterService systemParameterService;
    private final UtilityEmailClient emailClient;
    @Value("${applications.revision.sla-days.pl:7}")
    private int plSlaDays; // fallback default only (unused if system param available)
    @Value("${applications.revision.sla-days.cc:7}")
    private int ccSlaDays; // fallback default only (unused if system param available)
    

    @Override
    public Page<ApplicationSummaryDto> list(String categoryCode, Criteria criteria, Pageable pageable) {
        Criteria composed = (criteria == null || criteria.isEmpty())
            ? Criteria.where(SingleCriterion.eq("categoryCode", categoryCode))
            : criteria.and(SingleCriterion.eq("categoryCode", categoryCode));
        return applicationRepository.findAll(composed.toSpecification(specBuilder), pageable)
            .map(this::toSummary);
    }

    @Override
    public byte[] exportCsv(String categoryCode, Criteria criteria) {
        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM for Excel
        sb.append("\uFEFF");
        // Header aligned with requested report
        sb.append("Application No.,Full Name,Email Customer,Phone Number,Date Submission,Latest Status,WLF,AML,DHN,Application Status").append('\n');
        // Build composed criteria to enforce category
        Criteria composed = (criteria == null || criteria.isEmpty())
            ? Criteria.where(SingleCriterion.eq("categoryCode", categoryCode))
            : criteria.and(SingleCriterion.eq("categoryCode", categoryCode));
        List<CustomerApplication> apps = applicationRepository.findAll(composed.toSpecification(specBuilder));
        for (CustomerApplication e : apps) {
            String fullName = null;
            String email = null;
            String phone = null;
            String latestStatus = null;
            try {
                JsonNode node = new ObjectMapper().readTree(e.getPayloadJson());
                fullName = path(node, "names.fullName", "personal.fullName", "personal.names.fullName");
                email = path(node, "contact.email", "personal.contact.email");
                phone = path(node, "contact.mobile", "personal.contact.mobile");
            } catch (Exception ignore) { }
            // Latest status from last timeline entry if available
            String wlf = "";
            String aml = "";
            String dhn = "";
            try {
                List<ApplicationTimeline> tls = timelineRepository.findByApplicationOrderByCheckedAtAsc(e);
                if (tls != null && !tls.isEmpty()) {
                    ApplicationTimeline last = tls.get(tls.size() - 1);
                    latestStatus = last.getStepKey();
                    // walk through to take latest for each validation step
                    for (ApplicationTimeline t : tls) {
                        String key = t.getStepKey();
                        if ("VALIDATION_WLF".equalsIgnoreCase(key)) {
                            wlf = t.getMessage() != null ? t.getMessage() : t.getStatus();
                        } else if ("VALIDATION_CDD".equalsIgnoreCase(key)) {
                            aml = t.getMessage() != null ? t.getMessage() : t.getStatus();
                        } else if ("VALIDATION_DHN".equalsIgnoreCase(key)) {
                            dhn = t.getMessage() != null ? t.getMessage() : t.getStatus();
                        }
                    }
                }
            } catch (Exception ignore) { }

            // CSV row
            sb.append(csv(e.getApplicationNo())).append(',')
              .append(csv(fullName)).append(',')
              .append(csv(email)).append(',')
              .append(csv(phone)).append(',')
              .append(csv(e.getCreatedAt() == null ? null : e.getCreatedAt().atOffset(ZoneOffset.UTC).toString()))
              .append(',').append(csv(latestStatus))
              .append(',').append(csv(wlf))
              .append(',').append(csv(aml))
              .append(',').append(csv(dhn))
              .append(',').append(csv(e.getStatus()))
              .append('\n');
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String csv(String v) {
        if (v == null) return "";
        boolean q = v.contains(",") || v.contains("\n") || v.contains("\r") || v.contains("\"");
        String x = v.replace("\"", "\"\"");
        return q ? '"' + x + '"' : x;
    }

    @Override
    public ApplicationDetailDto get(String categoryCode, String applicationNo) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        return toDetail(app);
    }

    @Override
    public ApplicationDetailDto getById(String categoryCode, String id) {
        CustomerApplication app = applicationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        return toDetail(app);
    }

    @Override
    @Transactional
    public ApplicationDetailDto update(String categoryCode, String applicationNo, String payloadJson) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        app.setPayloadJson(payloadJson);
        applicationRepository.save(app);
        addTimeline(app, "ADMIN_EDITED", "SUCCESS", "Admin updated payload");
        return toDetail(app);
    }

    @Override
    @Transactional
    public void delete(String categoryCode, String applicationNo) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        applicationRepository.delete(app);
        // timeline auto-removed via FK cascade
    }

    @Override
    @Transactional
    public DecisionOutcomeDto decide(String categoryCode, String applicationNo, DecisionRequest req) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        DecisionOutcomeDto outcome = new DecisionOutcomeDto();
        if ("APPROVE".equalsIgnoreCase(req.getDecision())) {
            // Append L2 note if provided
            if (req.getNotes() != null && !req.getNotes().isBlank()) {
                var stOpt = reviewStateRepository.findByApplication(app);
                if (stOpt.isPresent()) {
                    try {
                        var root = objectMapper.readTree(stOpt.get().getStateJson());
                        ObjectNode notesObj = root.has("stepNotes") && root.get("stepNotes").isObject()
                            ? (ObjectNode) root.get("stepNotes")
                            : objectMapper.createObjectNode();
                        ArrayNode arr = notesObj.has("GLOBAL") && notesObj.get("GLOBAL").isArray()
                            ? (ArrayNode) notesObj.get("GLOBAL")
                            : objectMapper.createArrayNode();
                        var note = objectMapper.createObjectNode();
                        note.put("role", "L2");
                        note.put("actor", "admin");
                        note.put("message", req.getNotes());
                        note.put("createdAtUtc", OffsetDateTime.now().toString());
                        arr.add(note);
                        notesObj.set("GLOBAL", arr);
                        ((ObjectNode) root).set("stepNotes", notesObj);
                        var st = stOpt.get();
                        st.setStateJson(objectMapper.writeValueAsString(root));
                        reviewStateRepository.save(st);
                    } catch (Exception ignore) { }
                }
            }
            // On approve: if any toCustomer=true in latest draft, create revision and move to IN_REVISION.
            var stateOpt = reviewStateRepository.findByApplication(app);
            boolean hasToCustomer = false;
            java.util.List<FieldReviewItem> toCustomerItems = new java.util.ArrayList<>();
            if (stateOpt.isPresent()) {
                try {
                    JsonNode root = objectMapper.readTree(stateOpt.get().getStateJson());
                    JsonNode items = root.get("items");
                    if (items != null && items.isArray()) {
                        for (JsonNode n : items) {
                            var it = objectMapper.treeToValue(n, FieldReviewItem.class);
                            if (Boolean.TRUE.equals(it.getToCustomer())) {
                                hasToCustomer = true;
                                toCustomerItems.add(it);
                            }
                        }
                    }
                } catch (Exception ignore) { }
            }
            if (hasToCustomer) {
                // Create revision request/items
                var rr = new RevisionRequest();
                rr.setApplication(app);
                int sla = getRevisionSlaDays(categoryCode);
                rr.setDueDate(OffsetDateTime.now().plusDays(sla));
                rr.setStatus("OPEN");
                rr = revisionRequestRepository.save(rr);
                int count = 0;
                for (var it : toCustomerItems) {
                    RevisionItem ri = new RevisionItem();
                    ri.setRevision(rr);
                    String p = it.getPath();
                    if (p != null && p.startsWith("documents.")) {
                        ri.setKind("DOC");
                        ri.setKey(p.substring("documents.".length()));
                    } else {
                        ri.setKind("FIELD");
                        ri.setKey(p);
                    }
                    ri.setReason(it.getNote());
                    ri.setRequired(Boolean.TRUE);
                    revisionItemRepository.save(ri);
                    count++;
                }
                // Append stepNotes from decision (L2) to history if provided (create state if absent)
                if (req.getStepNotes() != null && !req.getStepNotes().isEmpty()) {
                    appendStepNotesHistory(app, "L2", "admin", req.getStepNotes());
                }
                app.setStatus(ApplicationStatus.IN_REVISION.name());
                applicationRepository.save(app);
                addTimeline(app, "REVISION_REQUESTED", "SUCCESS", "items=" + count);
                // Email applicant with revision request (best-effort)
                try { sendApplicantEmail(app, "Permohonan Revisi Data", "revision-requested", count, null); } catch (Exception ignore) { }
                outcome.setAction("REVISION_REQUESTED");
                outcome.setApplication(toDetail(app));
                return outcome;
            } else {
                // Move to validation (not final approve). Attach L2 step notes if provided (create state if absent)
                if (req.getStepNotes() != null && !req.getStepNotes().isEmpty()) {
                    appendStepNotesHistory(app, "L2", "admin", req.getStepNotes());
                }
                app.setStatus(ApplicationStatus.IN_DATA_VALIDATION.name());
                applicationRepository.save(app);
                addTimeline(app, "VALIDATION_STARTED", "SUCCESS", req.getNotes());
                validationCoordinatorService.startValidationPipeline(app.getId());
                outcome.setAction("MOVED_TO_VALIDATION");
                outcome.setApplication(toDetail(app));
                return outcome;
            }
        } else if ("REJECT".equalsIgnoreCase(req.getDecision())) {
            // Attach L2 step notes if provided (create state if absent)
            if (req.getStepNotes() != null && !req.getStepNotes().isEmpty()) {
                appendStepNotesHistory(app, "L2", "admin", req.getStepNotes());
            }
            // Return to L1 for re-check
            app.setStatus(ApplicationStatus.NEED_CHECK.name());
            applicationRepository.save(app);
            addTimeline(app, "RETURNED_TO_L1", "SUCCESS", req.getReasonCode());
            // Email applicant about rejection back to L1 (treat as rejection notification to customer)
            try { sendApplicantEmail(app, "Permohonan Ditolak", "approval-rejected", 0, req.getReasonCode()); } catch (Exception ignore) { }
            outcome.setAction("RETURNED_TO_L1");
            outcome.setApplication(toDetail(app));
            return outcome;
        } else {
            throw new IllegalArgumentException("Unsupported decision");
        }
    }

    private void appendStepNotesHistory(CustomerApplication app, String role, String actor, java.util.Map<String, String> stepNotes) {
        try {
            var stOpt = reviewStateRepository.findByApplication(app);
            ApplicationReviewState st = stOpt.orElseGet(() -> {
                var s = new ApplicationReviewState();
                s.setApplication(app);
                s.setUpdatedBy(actor);
                return s;
            });
            ObjectNode root;
            if (st.getStateJson() == null || st.getStateJson().isBlank()) {
                root = objectMapper.createObjectNode();
                root.put("cycleNo", 1);
            } else {
                root = (ObjectNode) objectMapper.readTree(st.getStateJson());
                if (!root.has("cycleNo")) root.put("cycleNo", 1);
            }
            ObjectNode notesObj = root.has("stepNotes") && root.get("stepNotes").isObject() ? (ObjectNode) root.get("stepNotes") : objectMapper.createObjectNode();
            for (var e : stepNotes.entrySet()) {
                ArrayNode arr = notesObj.has(e.getKey()) && notesObj.get(e.getKey()).isArray() ? (ArrayNode) notesObj.get(e.getKey()) : objectMapper.createArrayNode();
                var note = objectMapper.createObjectNode();
                note.put("role", role);
                note.put("actor", actor);
                note.put("message", e.getValue());
                note.put("createdAtUtc", OffsetDateTime.now().toString());
                arr.add(note);
                notesObj.set(e.getKey(), arr);
            }
            root.set("stepNotes", notesObj);
            st.setStateJson(objectMapper.writeValueAsString(root));
            st.setUpdatedBy(actor);
            reviewStateRepository.save(st);
        } catch (Exception ignore) { }
    }

    @Override
    @Transactional
    public boolean requestRevision(String categoryCode, String applicationNo, RevisionRequestDto req) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        int sla = getRevisionSlaDays(categoryCode);
        var rr = new RevisionRequest();
        rr.setApplication(app);
        rr.setDueDate(OffsetDateTime.now().plusDays(sla));
        rr.setStatus("OPEN");
        revisionRequestRepository.save(rr);
        addTimeline(app, "REVISION_REQUESTED", "SUCCESS", "SLA=" + sla + "d; Items=" + (req.getItems() == null ? 0 : req.getItems().size()));
        return true;
    }

    @Override
    public Page<ApplicationTimeline> timeline(String categoryCode, String applicationNo, Pageable pageable) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        List<ApplicationTimeline> list = timelineRepository.findByApplicationOrderByCheckedAtAsc(app);
        return new PageImpl<>(list, pageable, list.size());
    }

    private ApplicationSummaryDto toSummary(CustomerApplication e) {
        ApplicationSummaryDto dto = new ApplicationSummaryDto();
        dto.setId(e.getId());
        dto.setApplicationNo(e.getApplicationNo());
        dto.setCategoryCode(e.getCategoryCode());
        dto.setStatus(e.getStatus());
        dto.setSubmittedAt(e.getCreatedAt() == null ? null : e.getCreatedAt().atOffset(ZoneOffset.UTC));
        dto.setLatestUpdateAt(e.getUpdatedAt() == null ? null : e.getUpdatedAt().atOffset(ZoneOffset.UTC));
        // Best-effort extract fields from payloadJson
        try {
            JsonNode node = new ObjectMapper().readTree(e.getPayloadJson());
            // Names
            String fullName = path(node, "names.fullName", "personal.fullName", "personal.names.fullName");
            dto.setFullName(fullName);
            // Contact
            String email = path(node, "contact.email", "personal.contact.email");
            dto.setEmail(email);
            String phone = path(node, "contact.mobile", "personal.contact.mobile");
            dto.setPhone(phone);
            // Nominal (PL)
            String amountStr = path(node, "facility.amount");
            if (amountStr != null) {
                try {
                    long amount = Long.parseLong(amountStr);
            dto.setNominal("IDR "+NumberFormat.getIntegerInstance(Locale.US).format(amount));
                } catch (NumberFormatException ignore) { dto.setNominal(amountStr); }
            }
        } catch (Exception ignore) { }
        // Due date from latest revision request if any
        var latest = revisionRequestRepository.findFirstByApplicationOrderByCreatedAtDesc(e).orElse(null);
        if (latest != null) {
            dto.setDueDate(latest.getDueDate());
        }
        return dto;
    }

    private void sendApplicantEmail(CustomerApplication app, String subject, String template, int revisionItems, String reason) {
        try {
            String email = null;
            String submitterName = null;
            try {
                JsonNode node = new ObjectMapper().readTree(app.getPayloadJson());
                var c1 = node.path("personal").path("contact").path("email");
                if (c1.isTextual()) email = c1.asText();
                if ((email == null || email.isBlank())) {
                    var c2 = node.path("contact").path("email");
                    if (c2.isTextual()) email = c2.asText();
                }
                var nameNode = node.path("personal").path("fullName");
                if (nameNode.isTextual()) submitterName = nameNode.asText();
                if (submitterName == null || submitterName.isBlank()) {
                    submitterName = path(node, "names.fullName", "personal.names.fullName");
                }
            } catch (Exception ignore) { }
            if (email == null || email.isBlank()) return;
            String productName = app.getCategoryCode().equalsIgnoreCase("cc") ? "Credit Card" : "Personal Loan";
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("title", template.equals("approval-rejected") ? "Penolakan Permohonan" : (template.equals("revision-requested") ? "Permintaan Revisi Data" : "Notifikasi"));
            data.put("heading", data.get("title"));
            data.put("applicationNumber", app.getApplicationNo());
            data.put("product", productName);
            data.put("submitterName", submitterName != null ? submitterName : "Nasabah");
            if (revisionItems > 0) data.put("itemsCount", revisionItems);
            if (reason != null && !reason.isBlank()) data.put("reason", reason);
            data.put("url", "https://mayapada.co.id/public/" + app.getCategoryCode().toLowerCase() + "/status?no=" + app.getApplicationNo());
            emailClient.sendEmail(new String[]{email}, null, null, subject, template, data);
        } catch (Exception ignore) { }
    }

    private ApplicationDetailDto toDetail(CustomerApplication e) {
        ApplicationDetailDto dto = new ApplicationDetailDto();
        dto.setId(e.getId());
        dto.setApplicationNo(e.getApplicationNo());
        dto.setCategoryCode(e.getCategoryCode());
        dto.setStatus(e.getStatus());
        dto.setSubmittedAt(e.getCreatedAt() == null ? null : e.getCreatedAt().atOffset(ZoneOffset.UTC));
        try {
            var node = objectMapper.readTree(e.getPayloadJson());
            dto.setPayload(node);
            // attach lightweight extensions (placeholders; can be enriched later)
            dto.setAllowedActions(List.of("SAVE_REVIEW","REQUEST_REVISION","APPROVE","REJECT","UPDATE_NON_SENSITIVE","HANDOFF"));
            // include persisted review draft if exists
            var st = reviewStateRepository.findByApplication(e).orElse(null);
            if (st != null) {
                try {
                    var stateNode = objectMapper.readTree(st.getStateJson());
                    // expected structure { cycleNo, items: [...], stepNotes: { stepKey: [ { role, actor, message, createdAtUtc } ] } }
                    dto.setCycleNo(stateNode.path("cycleNo").isNumber() ? stateNode.path("cycleNo").asInt() : null);
                    dto.setFieldReview(stateNode.path("items"));
                    // latest notes map
                    var history = stateNode.path("stepNotes");
                    dto.setStepNotesHistory(history);
                    var latest = objectMapper.createObjectNode();
                    if (history != null && history.isObject()) {
                        Iterator<String> fields = history.fieldNames();
                        while (fields.hasNext()) {
                            String stepKey = fields.next();
                            var arr = history.path(stepKey);
                            if (arr.isArray() && arr.size() > 0) {
                                var last = arr.get(arr.size() - 1);
                                String msg = last.path("message").asText("");
                                latest.put(stepKey, msg);
                            }
                        }
                    }
                    // Reset draft stepNotes to empty; expose latest via stepNotesLatest
                    dto.setStepNotes(objectMapper.createObjectNode());
                    dto.setStepNotesLatest(latest);
                } catch (Exception ignore) { }
            }
            // Field policies from bootstrap (editablePaths/sensitivePaths) and expose bootstrap JSON for FE labels
            Optional<FormBootstrapTemplate> optTpl;
            if (e.getBootstrapVersion() != null && !e.getBootstrapVersion().isBlank()) {
                optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndVersion(e.getCategoryCode(), e.getBootstrapVersion());
                if (optTpl.isEmpty()) {
                    // fallback to latest active
                    optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(e.getCategoryCode());
                }
            } else {
                // legacy: try latest active
                optTpl = formBootstrapTemplateRepository.findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(e.getCategoryCode());
            }
            if (optTpl.isPresent()) {
                var tplNode = objectMapper.readTree(optTpl.get().getTemplateJson());
                // expose bootstrap for FE rendering needs (labels/steps); version-locked to application
                dto.setBootstrap(tplNode);

                var policies = objectMapper.createObjectNode();
                policies.set("editablePaths", extractPathsByFlag(tplNode, "editable"));
                policies.set("sensitivePaths", extractPathsByFlag(tplNode, "sensitive"));
                dto.setFieldPolicies(policies);

                // labels map: key path -> label from bootstrap widgets
                dto.setLabels(extractLabelsMap(tplNode));

                // compose reviewMatrix from template + payload + draft using payloadMapping if defined
                var draftItems = dto.getFieldReview();
                var payloadMapping = extractPayloadMapping(tplNode);
                var matrix = composeReviewMatrix(tplNode, node, draftItems, payloadMapping);
                dto.setReviewMatrix(matrix);
            }
            // include latest revision context if any
            var latestRevision = revisionRequestRepository.findFirstByApplicationOrderByCreatedAtDesc(e).orElse(null);
            if (latestRevision != null) {
                var revNode = objectMapper.createObjectNode();
                revNode.put("status", latestRevision.getStatus());
                revNode.put("dueDateUtc", latestRevision.getDueDate() == null ? null : latestRevision.getDueDate().toString());
                var items = revisionItemRepository.findByRevision(latestRevision);
                var arr = objectMapper.createArrayNode();
                for (var it : items) {
                    var n = objectMapper.createObjectNode();
                    n.put("kind", it.getKind());
                    n.put("key", it.getKey());
                    n.put("reason", it.getReason());
                    n.put("required", Boolean.TRUE.equals(it.getRequired()));
                    n.put("status", it.getStatus());
                    arr.add(n);
                }
                revNode.set("items", arr);
                dto.setRevision(revNode);
            }
        } catch (Exception ex) {
            dto.setPayload(null);
        }
        // Normalize nulls to empty structures for FE convenience
        if (dto.getFieldReview() == null || dto.getFieldReview().isMissingNode()) {
            dto.setFieldReview(objectMapper.createArrayNode());
        }
        if (dto.getStepNotes() == null || dto.getStepNotes().isMissingNode()) {
            dto.setStepNotes(objectMapper.createObjectNode());
        }
        if (dto.getFieldPolicies() == null || dto.getFieldPolicies().isMissingNode()) {
            var policies = objectMapper.createObjectNode();
            policies.set("editablePaths", objectMapper.createArrayNode());
            policies.set("sensitivePaths", objectMapper.createArrayNode());
            dto.setFieldPolicies(policies);
        }
        if (dto.getReviewMatrix() == null || dto.getReviewMatrix().isMissingNode()) {
            dto.setReviewMatrix(objectMapper.createArrayNode());
        }
        if (dto.getLabels() == null || dto.getLabels().isMissingNode()) {
            dto.setLabels(objectMapper.createObjectNode());
        }
        return dto;
    }

    private ArrayNode extractPathsByFlag(JsonNode bootstrap, String flagKey) {
        var arr = objectMapper.createArrayNode();
        var stepConfig = bootstrap.path("stepConfig");
        if (stepConfig.isObject()) {
            Iterator<String> it = stepConfig.fieldNames();
            while (it.hasNext()) {
                String stepKey = it.next();
                var widgets = stepConfig.path(stepKey).path("widgets");
                collectFlaggedPaths("", widgets, flagKey, arr);
            }
        }
        var postFlow = bootstrap.path("postFlow");
        if (postFlow.isArray()) {
            for (var section : postFlow) {
                var widgets = section.path("widgets");
                collectFlaggedPaths(section.path("key").asText(""), widgets, flagKey, arr);
            }
        }
        return arr;
    }

    private void collectFlaggedPaths(String prefix, JsonNode widgets, String flagKey, ArrayNode acc) {
        if (widgets == null || !widgets.isArray()) return;
        for (var w : widgets) {
            String key = w.path("key").asText(null);
            if (key == null || key.isEmpty()) continue;
            String type = w.path("widget").asText("");
            String uiPath = prefix == null || prefix.isEmpty() ? key : prefix + "." + key;
            if (w.path(flagKey).asBoolean(false) && !"Group".equals(type)) {
                acc.add(uiPath);
            }
            var children = w.path("children");
            if (children.isArray()) collectFlaggedPaths(uiPath, children, flagKey, acc);
        }
    }

    private ObjectNode extractLabelsMap(JsonNode bootstrap) {
        var labels = objectMapper.createObjectNode();
        var stepConfig = bootstrap.path("stepConfig");
        if (stepConfig.isObject()) {
            Iterator<String> it = stepConfig.fieldNames();
            while (it.hasNext()) {
                String stepKey = it.next();
                var widgets = stepConfig.path(stepKey).path("widgets");
                collectLabels("", widgets, labels);
            }
        }
        var postFlow = bootstrap.path("postFlow");
        if (postFlow.isArray()) {
            for (var section : postFlow) {
                var widgets = section.path("widgets");
                String prefix = section.path("key").asText("");
                collectLabels(prefix, widgets, labels);
            }
        }
        return labels;
    }

    private void collectLabels(String prefix, JsonNode widgets, ObjectNode acc) {
        if (widgets == null || !widgets.isArray()) return;
        for (var w : widgets) {
            String key = w.path("key").asText(null);
            if (key == null || key.isEmpty()) continue;
            String label = w.hasNonNull("label") ? w.path("label").asText("") : w.path("title").asText("");
            String type = w.path("widget").asText("");
            String uiPath = prefix == null || prefix.isEmpty() ? key : prefix + "." + key;
            if (!label.isEmpty() && !"Group".equals(type)) {
                acc.put(uiPath, label);
            }
            var children = w.path("children");
            if (children.isArray()) collectLabels(uiPath, children, acc);
        }
    }

    private Map<String, String> extractPayloadMapping(com.fasterxml.jackson.databind.JsonNode bootstrap) {
        Map<String, String> map = new HashMap<>();
        // Prefer submit.payloadMapping if present
        var submit = bootstrap.path("submit");
        var payloadMapping = submit.path("payloadMapping");
        if (payloadMapping.isObject()) {
            Iterator<String> it = payloadMapping.fieldNames();
            while (it.hasNext()) {
                String uiPath = it.next();
                String payloadPath = payloadMapping.path(uiPath).asText(null);
                if (payloadPath != null && !payloadPath.isBlank()) {
                    map.put(uiPath, payloadPath);
                }
            }
        }
        return map;
    }

    private ArrayNode composeReviewMatrix(
        JsonNode bootstrap,
        JsonNode payload,
        JsonNode draftItems,
        Map<String, String> payloadMapping) {
        var matrix = objectMapper.createArrayNode();
        // Build a map for quick access to draft by path
        Map<String, JsonNode> draftByPath = new HashMap<>();
        if (draftItems != null && draftItems.isArray()) {
            for (var it : draftItems) {
                String p = it.path("path").asText(null);
                if (p != null) draftByPath.put(p, it);
            }
        }
        var stepConfig = bootstrap.path("stepConfig");
        // 1) Follow order defined by bootstrap.steps if present
        var steps = bootstrap.path("steps");
        java.util.Set<String> visited = new java.util.LinkedHashSet<>();
        if (steps != null && steps.isArray() && stepConfig.isObject()) {
            for (var s : steps) {
                String stepKey = s.path("key").asText(null);
                if (stepKey == null || !stepConfig.has(stepKey)) continue;
                var widgets = stepConfig.path(stepKey).path("widgets");
                collectMatrix(stepKey, "", widgets, payload, draftByPath, payloadMapping, matrix);
                visited.add(stepKey);
            }
        }
        // 2) Append any leftover stepConfig sections not listed in steps (stable object order)
        if (stepConfig.isObject()) {
            Iterator<String> it = stepConfig.fieldNames();
            while (it.hasNext()) {
                String stepKey = it.next();
                if (visited.contains(stepKey)) continue;
                var widgets = stepConfig.path(stepKey).path("widgets");
                collectMatrix(stepKey, "", widgets, payload, draftByPath, payloadMapping, matrix);
            }
        }
        return matrix;
    }

    private void collectMatrix(String stepKey, String prefix, JsonNode widgets,
                               JsonNode payload,
                               Map<String, JsonNode> draftByPath,
                               Map<String, String> payloadMapping,
                               ArrayNode acc) {
        if (widgets == null || !widgets.isArray()) return;
        for (var w : widgets) {
            String key = w.path("key").asText(null);
            if (key == null || key.isEmpty()) continue;
            String type = w.path("widget").asText("");
            String label = w.path("label").asText("");
            boolean required = w.path("required").asBoolean(false);
            boolean visible = w.path("visible").asBoolean(true);
            boolean adminEditable = w.path("editable").asBoolean(false);
            boolean sensitive = w.path("sensitive").asBoolean(false);
            String uiPath = prefix == null || prefix.isEmpty() ? key : prefix + "." + key;

            if (!"Group".equals(type)) {
                var item = objectMapper.createObjectNode();
                item.put("stepKey", stepKey);
                item.put("key", uiPath);
                item.put("label", label);
                item.put("type", type);
                item.put("required", required);
                item.put("visible", visible);
                item.put("adminEditable", adminEditable);
                item.put("sensitive", sensitive);
                // value from payload; use mapping if uiPath differs from payload path
                String mappedPath = payloadMapping.getOrDefault(uiPath, uiPath);
                item.set("value", getNodeAtPath(payload, mappedPath));
                // merge draft states if present
                var draft = draftByPath.get(uiPath);
                if (draft != null) {
                    if (draft.has("validateOk")) item.set("validateOk", draft.get("validateOk"));
                    if (draft.has("toCustomer")) item.set("toCustomer", draft.get("toCustomer"));
                    if (draft.has("revisionValue")) item.set("revisionValue", draft.get("revisionValue"));
                    if (draft.has("note")) item.set("note", draft.get("note"));
                } else {
                    item.putNull("validateOk");
                    item.put("toCustomer", false);
                    item.putNull("revisionValue");
                    item.putNull("note");
                }
                acc.add(item);
            }

            var children = w.path("children");
            if (children.isArray()) collectMatrix(stepKey, uiPath, children, payload, draftByPath, payloadMapping, acc);
        }
    }

    private JsonNode getNodeAtPath(JsonNode root, String dottedPath) {
        if (root == null || dottedPath == null || dottedPath.isBlank()) return NullNode.getInstance();
        String[] parts = dottedPath.split("\\.");
        JsonNode cur = root;
        for (String part : parts) {
            if (cur == null || cur.isNull()) return NullNode.getInstance();
            cur = cur.get(part);
        }
        return cur == null ? NullNode.getInstance() : cur;
    }

    private void addTimeline(CustomerApplication app, String stepKey, String status, String message) {
        ApplicationTimeline tl = new ApplicationTimeline();
        tl.setApplication(app);
        tl.setStepKey(stepKey);
        tl.setStatus(status);
        tl.setMessage(message);
        tl.setCheckedAt(OffsetDateTime.now());
        timelineRepository.save(tl);
    }

    private static String path(JsonNode root, String... dotted) {
        for (String p : dotted) {
            String[] parts = p.split("\\.");
            JsonNode cur = root;
            boolean ok = true;
            for (String part : parts) {
                if (cur == null) { ok = false; break; }
                cur = cur.get(part);
            }
            if (ok && cur != null && !cur.isNull()) {
                if (cur.isValueNode()) return cur.asText();
                // If array of uploads etc., fallback to text()
                return cur.toString();
            }
        }
        return null;
    }

    private static String getStringAtPath(JsonNode root, String dottedPath) {
        if (root == null || dottedPath == null || dottedPath.isBlank()) return null;
        String[] parts = dottedPath.split("\\.");
        JsonNode cur = root;
        for (String part : parts) {
            if (cur == null) return null;
            cur = cur.get(part);
        }
        if (cur == null || cur.isNull()) return null;
        return cur.isValueNode() ? cur.asText() : cur.toString();
    }

    private static void setValueAtPath(ObjectNode root, String dottedPath, JsonNode newValue) {
        if (root == null || dottedPath == null || dottedPath.isBlank()) return;
        String[] parts = dottedPath.split("\\.");
        ObjectNode cur = root;
        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            JsonNode next = cur.get(part);
            if (!(next instanceof ObjectNode)) {
                ObjectNode created = cur.objectNode();
                cur.set(part, created);
                cur = created;
            } else {
                cur = (ObjectNode) next;
            }
        }
        String last = parts[parts.length - 1];
        cur.set(last, newValue == null ? NullNode.getInstance() : newValue);
    }

    // ===== Review & Edits =====
    @Override
    @Transactional
    public void saveReview(String categoryCode, String applicationNo, SaveReviewRequest request, String actor) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        try {
            // Build new state and merge with existing
            var root = objectMapper.createObjectNode();
            var existing = reviewStateRepository.findByApplication(app).orElse(null);
            int nextCycle = 1;
            ObjectNode mergedHistory = objectMapper.createObjectNode();
            if (existing != null) {
                try {
                    var n = objectMapper.readTree(existing.getStateJson());
                    if (n.has("cycleNo") && n.path("cycleNo").isNumber()) nextCycle = n.path("cycleNo").asInt() + 1;
                    var prevHist = n.path("stepNotes");
                    if (prevHist != null && prevHist.isObject()) {
                        mergedHistory = (ObjectNode) prevHist.deepCopy();
                    }
                } catch (Exception ignore) { }
            }
            root.put("cycleNo", nextCycle);
            root.putPOJO("items", request.getItems());
            if (request.getStepNotes() != null) {
                for (var e : request.getStepNotes().entrySet()) {
                    ArrayNode arr = mergedHistory.has(e.getKey()) && mergedHistory.get(e.getKey()).isArray()
                        ? (ArrayNode) mergedHistory.get(e.getKey())
                        : objectMapper.createArrayNode();
                    var note = objectMapper.createObjectNode();
                    note.put("role", "L1");
                    note.put("actor", actor);
                    note.put("message", e.getValue());
                    note.put("createdAtUtc", OffsetDateTime.now().toString());
                    arr.add(note);
                    mergedHistory.set(e.getKey(), arr);
                }
            }
            root.set("stepNotes", mergedHistory);
            String json = root.toString();
            var stateOpt = reviewStateRepository.findByApplication(app);
            ApplicationReviewState state = stateOpt.orElseGet(() -> {
                var s = new ApplicationReviewState();
                s.setApplication(app);
                return s;
            });
            state.setStateJson(json);
            state.setUpdatedBy(actor);
            reviewStateRepository.save(state);
            addTimeline(app, "REVIEW_SAVED", "SUCCESS", "items=" + (request.getItems() == null ? 0 : request.getItems().size()));

            // Auto-next rules:
            // 1) If any toCustomer=true in draft → immediately create revision and move to IN_REVISION (regardless of supervisor)
            // 2) Else if supervisor exists → handoff to L2
            // 3) Else → move to validation
            boolean hasToCustomer = false;
            int revisionCount = 0;
            if (request.getItems() != null) {
                for (var it : request.getItems()) {
                    if (Boolean.TRUE.equals(it.getToCustomer())) { hasToCustomer = true; break; }
                }
            }
            if (hasToCustomer) {
                var rr = new RevisionRequest();
                rr.setApplication(app);
                int sla = getRevisionSlaDays(categoryCode);
                rr.setDueDate(OffsetDateTime.now().plusDays(sla));
                rr.setStatus("OPEN");
                rr = revisionRequestRepository.save(rr);
                if (request.getItems() != null) {
                    for (var it : request.getItems()) {
                        if (!Boolean.TRUE.equals(it.getToCustomer())) continue;
                        RevisionItem ri = new RevisionItem();
                        ri.setRevision(rr);
                        String p = it.getPath();
                        if (p != null && p.startsWith("documents.")) {
                            ri.setKind("DOC");
                            ri.setKey(p.substring("documents.".length()));
                        } else {
                            ri.setKind("FIELD");
                            ri.setKey(p);
                        }
                        ri.setReason(it.getNote());
                        ri.setRequired(Boolean.TRUE);
                        revisionItemRepository.save(ri);
                        revisionCount++;
                    }
                }
                app.setStatus(ApplicationStatus.IN_REVISION.name());
                applicationRepository.save(app);
                addTimeline(app, "REVISION_REQUESTED", "SUCCESS", "items=" + revisionCount);
            } else {
                boolean hasSupervisor = supervisorService.hasSupervisor(actor);
                if (hasSupervisor) {
                    app.setStatus(ApplicationStatus.READY_TO_REVIEW.name());
                    applicationRepository.save(app);
                    addTimeline(app, "HANDOFF_L2", "SUCCESS", "Assigned to L2");
                } else {
                    app.setStatus(ApplicationStatus.IN_DATA_VALIDATION.name());
                    applicationRepository.save(app);
                    addTimeline(app, "VALIDATION_STARTED", "SUCCESS", "Auto-next: no supervisor");
                    validationCoordinatorService.startValidationPipeline(app.getId());
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to save review state", e);
        }
    }

    @Override
    @Transactional
    public boolean submitRevisionFromReview(String categoryCode, String applicationNo, String actor) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        var stateOpt = reviewStateRepository.findByApplication(app);
        if (stateOpt.isEmpty()) return false;
        try {
            JsonNode root = objectMapper.readTree(stateOpt.get().getStateJson());
            JsonNode items = root.get("items");
            if (items == null || !items.isArray()) return false;

            List<FieldReviewItem> list = new ArrayList<>();
            for (JsonNode n : items) {
                var it = objectMapper.treeToValue(n, FieldReviewItem.class);
                if (Boolean.TRUE.equals(it.getToCustomer())) list.add(it);
            }
            if (list.isEmpty()) return false;

            var rr = new RevisionRequest();
            rr.setApplication(app);
            int sla = getRevisionSlaDays(categoryCode);
            rr.setDueDate(OffsetDateTime.now().plusDays(sla));
            rr.setStatus("OPEN");
            rr = revisionRequestRepository.save(rr);

            for (var it : list) {
                RevisionItem ri = new RevisionItem();
                ri.setRevision(rr);
                String p = it.getPath();
                if (p != null && p.startsWith("documents.")) {
                    ri.setKind("DOC");
                    ri.setKey(p.substring("documents.".length()));
                } else {
                    ri.setKind("FIELD");
                    ri.setKey(p);
                }
                ri.setReason(it.getNote());
                ri.setRequired(Boolean.TRUE);
                revisionItemRepository.save(ri);
            }

            app.setStatus(ApplicationStatus.IN_REVISION.name());
            applicationRepository.save(app);
            addTimeline(app, "REVISION_REQUESTED", "SUCCESS", "items=" + list.size());
            return true;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to submit revision from review", e);
        }
    }

    private int getRevisionSlaDays(String categoryCode) {
        try {
            if (categoryCode != null && categoryCode.equalsIgnoreCase("PL")) {
                return systemParameterService.getInt("revision.sla-days.pl", plSlaDays);
            }
            if (categoryCode != null && categoryCode.equalsIgnoreCase("CC")) {
                return systemParameterService.getInt("revision.sla-days.cc", ccSlaDays);
            }
            return systemParameterService.getInt("revision.sla-days.pl", plSlaDays);
        } catch (Exception e) {
            return categoryCode != null && categoryCode.equalsIgnoreCase("CC") ? ccSlaDays : plSlaDays;
        }
    }

    @Override
    @Transactional
    public void applyEdits(String categoryCode, String applicationNo, AdminEditsRequest request, String actor) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        try {
            ObjectNode payload = (ObjectNode) objectMapper.readTree(app.getPayloadJson());
            int count = 0;
            if (request.getItems() != null) {
                for (var it : request.getItems()) {
                    String old = getStringAtPath(payload, it.getPath());
                    setValueAtPath(payload, it.getPath(), it.getNewValue());

                    var h = new ApplicationEditHistory();
                    h.setApplication(app);
                    h.setPath(it.getPath());
                    h.setOldValue(old);
                    h.setNewValue(it.getNewValue() == null ? null : it.getNewValue().toString());
                    h.setNote(it.getNote());
                    h.setActor(actor);
                    editHistoryRepository.save(h);
                    count++;
                }
            }
            app.setPayloadJson(objectMapper.writeValueAsString(payload));
            applicationRepository.save(app);
            addTimeline(app, "ADMIN_EDITED", "SUCCESS", "fields=" + count);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to apply edits", e);
        }
    }

    @Override
    @Transactional
    public void handoff(String categoryCode, String applicationNo, String actor) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        boolean hasSupervisor = supervisorService.hasSupervisor(actor);
        if (hasSupervisor) {
            app.setStatus("READY_TO_REVIEW");
            addTimeline(app, "HANDOFF_L2", "SUCCESS", "Assigned to L2");
        } else {
            app.setStatus("IN_DATA_VALIDATION");
            addTimeline(app, "VALIDATION_STARTED", "SUCCESS", "No supervisor; proceed validation");
            validationCoordinatorService.startValidationPipeline(app.getId());
        }
        applicationRepository.save(app);
    }
}


