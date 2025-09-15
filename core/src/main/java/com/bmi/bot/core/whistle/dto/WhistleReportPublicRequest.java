package com.bmi.bot.core.whistle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WhistleReportPublicRequest {
    private String productCategoryCode; // optional
    private String reporterName; // optional
    private String reporterEmail; // optional
    private String reporterPhone; // optional
    @NotBlank
    private String subject;
    @NotBlank
    private String description;
    private String attachmentFileId;
    @NotBlank
    private String captchaToken;
}
