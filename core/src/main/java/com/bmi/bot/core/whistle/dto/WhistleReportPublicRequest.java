package com.bmi.bot.core.whistle.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WhistleReportPublicRequest {
    @NotBlank
    @Size(min = 3, message = "reporterName must be at least 3 characters")
    private String reporterName;
    @NotBlank
    @Email(message = "reporterEmail must be a valid email")
    private String reporterEmail;
    @NotBlank
    @Pattern(regexp = "^\\+?\\d{8,15}$", message = "reporterPhone must be 8-15 digits, optional leading +")
    private String reporterPhone;
    @NotNull
    private WhistleCategory category; // Enum
    @NotBlank
    @Size(min = 3, message = "reportedPersonName must be at least 3 characters")
    private String reportedPersonName;
    @NotBlank
    private String reportedPersonPosition;
    @NotBlank
    private String timeOfIncident;
    @NotBlank
    private String location;
    @NotBlank
    private String chronology;
    @Size(max = 64, message = "nominal must be at most 64 characters")
    private String nominal;
    private String attachmentFileId;
    private String captchaToken;
}
