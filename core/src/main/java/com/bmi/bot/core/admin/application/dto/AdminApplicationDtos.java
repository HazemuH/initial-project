package com.bmi.bot.core.admin.application.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.time.OffsetDateTime;

public class AdminApplicationDtos {

    @Data
    public static class ApplicationSummaryDto {
        private String id;
        private String applicationNo;
        private String categoryCode;
        private String status;
        private OffsetDateTime submittedAt;
        private String fullName;
        private String email;
        private String phone;
        private String nominal; // formatted amount string
        private OffsetDateTime latestUpdateAt;
        private OffsetDateTime dueDate;
    }

    @Data
    public static class FieldReviewItem {
        private String path;
        private Boolean validateOk;
        private Boolean toCustomer;
        private JsonNode revisionValue;
        private String note;
    }

    @Data
    public static class SaveReviewRequest {
        private java.util.List<FieldReviewItem> items;
        // Optional: step-level notes keyed by stepKey from bootstrap (e.g., step1, step2)
        private java.util.Map<String, String> stepNotes;
    }

    @Data
    public static class AdminEditItem {
        private String path;
        private JsonNode newValue;
        private String note;
    }

    @Data
    public static class AdminEditsRequest {
        private java.util.List<AdminEditItem> items;
    }

    @Data
    public static class ApplicationDetailDto {
        private String id;
        private String applicationNo;
        private String categoryCode;
        private String status;
        private OffsetDateTime submittedAt;
        private JsonNode payload;
        // Extended context for admin UI
        private JsonNode fieldPolicies; // { editablePaths:[], sensitivePaths:[] }
        private JsonNode fieldReview;   // persisted draft matrix if any
        private JsonNode stepNotes;     // { stepKey: note }
        private JsonNode stepNotesLatest; // { stepKey: latest message string }
        private JsonNode stepNotesHistory; // { stepKey: [ { role, actor, message, createdAtUtc } ] }
        private Integer cycleNo; // review cycle number
        private java.util.List<String> allowedActions; // SAVE_REVIEW, REQUEST_REVISION, APPROVE, REJECT, UPDATE_NON_SENSITIVE, HANDOFF
        private JsonNode reviewMatrix;  // composed server-side for FE rendering
        private JsonNode bootstrap;     // optional bootstrap for labels
        private JsonNode files;         // optional file meta map if needed
        private JsonNode labels;        // resolved labels map
        private JsonNode revision;      // latest revision context { dueDateUtc, items[] }
    }

    @Data
    public static class DecisionRequest {
        private String decision; // APPROVE | REJECT
        private String reasonCode; // on reject
        private String notes;
        private Long approvedLimit; // optional
        // Optional: step-level notes keyed by stepKey from bootstrap (e.g., step1, step2)
        private java.util.Map<String, String> stepNotes;
    }

    @Data
    public static class DecisionOutcomeDto {
        private String action; // REVISION_REQUESTED | MOVED_TO_VALIDATION | APPROVED | REJECTED
        private ApplicationDetailDto application;
    }

    @Data
    public static class RevisionItemDto {
        private String path; // payload path
        private String message;
        private boolean required;
    }

    @Data
    public static class RevisionRequestDto {
        private int slaDays;
        private java.util.List<RevisionItemDto> items;
    }
}


