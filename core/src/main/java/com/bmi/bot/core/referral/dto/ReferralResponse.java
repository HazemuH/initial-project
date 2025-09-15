package com.bmi.bot.core.referral.dto;

import lombok.Data;

@Data
public class ReferralResponse {
    private String id;
    private String productCategoryId;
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
