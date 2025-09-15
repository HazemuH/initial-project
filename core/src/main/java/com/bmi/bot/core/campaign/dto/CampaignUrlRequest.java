package com.bmi.bot.core.campaign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CampaignUrlRequest {
    @NotBlank
    private String productCategoryId;
    @NotBlank
    private String name;
    @NotBlank
    private String baseUrl;
    @NotBlank
    private String utmSource;
    @NotBlank
    private String utmMedium;
    @NotBlank
    private String utmCampaign;
    private String utmContent;
    private String utmTerm;
    private LocalDate startDate;
    private LocalDate endDate;
    @NotNull
    private Boolean active;
}
