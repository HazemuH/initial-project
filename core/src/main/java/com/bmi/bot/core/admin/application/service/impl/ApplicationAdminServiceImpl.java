package com.bmi.bot.core.admin.application.service.impl;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.RevisionRequestDto;
import com.bmi.bot.core.admin.application.service.ApplicationAdminService;
import com.bmi.bot.core.publicapi.entity.ApplicationTimeline;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.publicapi.repository.ApplicationTimelineRepository;
import com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationAdminServiceImpl implements ApplicationAdminService {

    private final CustomerApplicationRepository applicationRepository;
    private final ApplicationTimelineRepository timelineRepository;
    private final com.bmi.bot.core.publicapi.specification.CustomerApplicationSpecificationBuilder specBuilder;
    @org.springframework.beans.factory.annotation.Value("${applications.revision.sla-days.pl:7}")
    private int plSlaDays;
    @org.springframework.beans.factory.annotation.Value("${applications.revision.sla-days.cc:7}")
    private int ccSlaDays;
    private final com.bmi.bot.core.publicapi.repository.RevisionRequestRepository revisionRequestRepository;

    @Override
    public Page<ApplicationSummaryDto> list(String categoryCode, Criteria criteria, Pageable pageable) {
        com.bmi.common.specification.criteria.Criteria composed = (criteria == null || criteria.isEmpty())
            ? com.bmi.common.specification.criteria.Criteria.where(
                com.bmi.common.specification.criteria.SingleCriterion.eq("categoryCode", categoryCode))
            : criteria.and(com.bmi.common.specification.criteria.SingleCriterion.eq("categoryCode", categoryCode));
        return applicationRepository.findAll(composed.toSpecification(specBuilder), pageable)
            .map(this::toSummary);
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
    public ApplicationDetailDto decide(String categoryCode, String applicationNo, DecisionRequest req) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        if ("APPROVE".equalsIgnoreCase(req.getDecision())) {
            app.setStatus("APPROVED");
            addTimeline(app, "APPROVED", "SUCCESS", req.getNotes());
        } else if ("REJECT".equalsIgnoreCase(req.getDecision())) {
            app.setStatus("REJECTED");
            addTimeline(app, "REJECTED", "SUCCESS", req.getReasonCode());
        } else {
            throw new IllegalArgumentException("Unsupported decision");
        }
        applicationRepository.save(app);
        return toDetail(app);
    }

    @Override
    @Transactional
    public boolean requestRevision(String categoryCode, String applicationNo, RevisionRequestDto req) {
        CustomerApplication app = applicationRepository.findByApplicationNo(applicationNo)
            .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (!app.getCategoryCode().equalsIgnoreCase(categoryCode)) {
            throw new IllegalArgumentException("Category mismatch");
        }
        int sla = categoryCode.equalsIgnoreCase("PL") ? plSlaDays : ccSlaDays;
        var rr = new com.bmi.bot.core.publicapi.entity.RevisionRequest();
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
        java.util.List<ApplicationTimeline> list = timelineRepository.findByApplicationOrderByCheckedAtAsc(app);
        return new org.springframework.data.domain.PageImpl<>(list, pageable, list.size());
    }

    private ApplicationSummaryDto toSummary(CustomerApplication e) {
        ApplicationSummaryDto dto = new ApplicationSummaryDto();
        dto.setId(e.getId());
        dto.setApplicationNo(e.getApplicationNo());
        dto.setCategoryCode(e.getCategoryCode());
        dto.setStatus(e.getStatus());
        dto.setSubmittedAt(e.getCreatedAt() == null ? null : e.getCreatedAt().atOffset(java.time.ZoneOffset.UTC));
        dto.setLatestUpdateAt(e.getUpdatedAt() == null ? null : e.getUpdatedAt().atOffset(java.time.ZoneOffset.UTC));
        // Best-effort extract fields from payloadJson
        try {
            com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(e.getPayloadJson());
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
                    dto.setNominal("IDR "+java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(amount));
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

    private ApplicationDetailDto toDetail(CustomerApplication e) {
        ApplicationDetailDto dto = new ApplicationDetailDto();
        dto.setId(e.getId());
        dto.setApplicationNo(e.getApplicationNo());
        dto.setCategoryCode(e.getCategoryCode());
        dto.setStatus(e.getStatus());
        dto.setSubmittedAt(e.getCreatedAt() == null ? null : e.getCreatedAt().atOffset(java.time.ZoneOffset.UTC));
        try {
            dto.setPayload(new com.fasterxml.jackson.databind.ObjectMapper().readTree(e.getPayloadJson()));
        } catch (Exception ex) {
            dto.setPayload(null);
        }
        return dto;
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

    private static String path(com.fasterxml.jackson.databind.JsonNode root, String... dotted) {
        for (String p : dotted) {
            String[] parts = p.split("\\.");
            com.fasterxml.jackson.databind.JsonNode cur = root;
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
}


