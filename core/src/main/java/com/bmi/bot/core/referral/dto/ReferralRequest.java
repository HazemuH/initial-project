package com.bmi.bot.core.referral.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReferralRequest {
    @NotBlank
    private String productCategoryId;
    @NotBlank
    private String referralName;
    private String referralCode; // if null, backend can generate on create
    @NotBlank
    private String campaignPartner;
    private String salesId;
    @Email
    private String picEmail;
    private String description;
    @NotNull
    private Boolean active;
}
