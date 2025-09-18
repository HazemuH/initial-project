package com.bmi.bot.core.publicapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PublicApplicationSubmitResponse {
    private String applicationNo;
    private String submittedAtUtc;
}


