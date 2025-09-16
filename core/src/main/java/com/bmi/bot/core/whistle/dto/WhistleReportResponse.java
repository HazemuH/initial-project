package com.bmi.bot.core.whistle.dto;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import lombok.Data;

@Data
public class WhistleReportResponse {
    private String id;
    private String ticketNo;
    private ProductCategoryResponse productCategory;
    private String category;
    private String reportedPersonName;
    private String reportedPersonPosition;
    private String timeOfIncident;
    private String location;
    private String chronology;
    private String nominal;
    private String status;
    private String reporterName;
    private String reporterEmail;
    private String reporterPhone;
    private String attachmentFileId;
}
