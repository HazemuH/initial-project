package com.bmi.bot.core.campaign.dto;

import com.bmi.bot.core.product.dto.ProductCategoryResponse;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CampaignUrlResponse {
    private String id;
    private ProductCategoryResponse productCategory;
    private String name;
    private String baseUrl;
    private String generatedUrl;
    private String utmSource;
    private String utmMedium;
    private String utmCampaign;
    private String utmContent;
    private String utmTerm;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalConversion;
    private String status;
    private Boolean isActive;
}
