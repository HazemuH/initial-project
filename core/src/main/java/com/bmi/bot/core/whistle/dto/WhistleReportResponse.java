package com.bmi.bot.core.whistle.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WhistleReportResponse {
    private String id;
    private String ticketNo;
    private String category;
    private String reportedPersonName;
    private String reportedPersonPosition;
    private String timeOfIncident;
    private String location;
    private String chronology;
    private String nominal;
    private String status;
    private String adminNote;
    private String reporterName;
    private String reporterEmail;
    private String reporterPhone;
    private String attachmentFileId;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
