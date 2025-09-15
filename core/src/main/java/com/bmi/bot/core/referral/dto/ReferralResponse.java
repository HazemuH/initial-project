package com.bmi.bot.core.referral.dto;

import lombok.Data;
import com.bmi.bot.core.product.dto.ProductCategoryResponse;

@Data
public class ReferralResponse {
    private String id;
    private ProductCategoryResponse productCategory;
    private String referralName;
    private String referralCode;
    private String campaignPartner;
    private String salesId;
    private String picEmail;
    private String description;
    private Integer totalConversion;
    private String status;
    private Boolean isActive;
}
