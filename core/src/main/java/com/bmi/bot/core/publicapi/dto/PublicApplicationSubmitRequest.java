package com.bmi.bot.core.publicapi.dto;

import lombok.Data;

import java.util.Map;

@Data
public class PublicApplicationSubmitRequest {
    private String identityType;
    private Map<String, String> documents; // docType -> fileId
    private Map<String, Object> personal;
    private Map<String, Object> employment;
    private Map<String, Object> loan;
    private Map<String, Object> disbursement;
    private Map<String, Object> consent;
}


