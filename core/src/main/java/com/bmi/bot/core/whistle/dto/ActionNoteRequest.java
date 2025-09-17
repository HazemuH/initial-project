package com.bmi.bot.core.whistle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActionNoteRequest {
    @NotBlank
    private String note;
}


