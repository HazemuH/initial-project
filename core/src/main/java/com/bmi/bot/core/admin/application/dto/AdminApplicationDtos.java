package com.bmi.bot.core.admin.application.dto;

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
    public static class ApplicationDetailDto {
        private String id;
        private String applicationNo;
        private String categoryCode;
        private String status;
        private OffsetDateTime submittedAt;
        private com.fasterxml.jackson.databind.JsonNode payload;
    }

    @Data
    public static class DecisionRequest {
        private String decision; // APPROVE | REJECT
        private String reasonCode; // on reject
        private String notes;
        private Long approvedLimit; // optional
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


