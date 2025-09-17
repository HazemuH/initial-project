package com.bmi.bot.core.whistle.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WhistleStatusHistoryResponse {
    private String id;
    private String reportId;
    private String fromStatus;
    private String toStatus;
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;
}


