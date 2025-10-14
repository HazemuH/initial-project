package com.bmi.bot.core.publicapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusOtpSendRequest {
    @NotBlank
    private String applicationNumber;

    @NotBlank
    @Email
    private String email;
}


