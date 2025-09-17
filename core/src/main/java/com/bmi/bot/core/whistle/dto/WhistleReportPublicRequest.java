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
    private String category; // Fraud | Pelanggaran Kode Etik | Benturan Kepentingan | Pelanggaran Hukum | Lainnya
    private String reportedPersonName; // optional
    private String reportedPersonPosition; // optional
    @NotBlank
    private String timeOfIncident; // free text period/date as per form
    @NotBlank
    private String location; // free text
    @NotBlank
    private String chronology; // Kronologis Kejadian
    private String nominal; // optional, free text amount
    private String attachmentFileId;
    @NotBlank
    private String captchaToken;
}
