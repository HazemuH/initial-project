package com.bmi.bot.core.publicapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusResponse {
    private String applicationNumber;
    private String product; // PL or CC
    private String productName;
    private String status; // internal
    private String customerStatus; // IN_PROGRESS | APPROVED | REJECTED
    private String statusLabel; // e.g., "Sedang Diproses"
    private String stage; // optional internal stage
    private String lastUpdatedAt;
    private String customerName;
    private String cardSelected; // CC only
    private String creditLimitBand; // CC only
}


