package com.bmi.bot.core.publicapi.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PublicApplicationSubmitRequest {
    // Optional: client echoes back configVersion from bootstrap; persisted as bootstrapVersion
    private String configVersion;
    private String identityType;
    // documents: docType -> fileId
    private Map<String, String> documents;

    // Pre-screen selections (e.g., card type, selection)
    private Map<String, Object> product;

    private Map<String, Object> personal;
    private Map<String, Object> employment;
    private Map<String, Object> ktpAddress;
    private Boolean sameAsId;
    private Map<String, Object> domicileAddress;
    private Map<String, Object> emergency;
    private Map<String, Object> additional;

    // Accept both "loan" and "facility" from clients, persist as "facility"
    @JsonAlias({"loan", "facility"})
    private Map<String, Object> facility;

    private Map<String, Object> disbursement;

    // Accept both "consent" and "flags" from clients, persist as "flags"
    @JsonAlias({"consent", "flags"})
    private Map<String, Object> flags;
}


