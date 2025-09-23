package com.bmi.bot.core.master.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MasterLoanTenorRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotNull
    private Integer sequence;

    @NotNull
    private Boolean isActive;

    @NotNull
    @Min(1)
    private Integer months;
}


