package com.bmi.bot.core.whistle.dto;

import lombok.Data;

@Data
public class WhistleReportResponse {
    private String id;
    private String ticketNo;
    private String productCategoryId;
    private String subject;
    private String description;
    private String status;
    private String reporterName;
    private String reporterEmail;
    private String reporterPhone;
    private String attachmentFileId;
}
