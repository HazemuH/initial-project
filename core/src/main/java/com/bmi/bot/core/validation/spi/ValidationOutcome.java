package com.bmi.bot.core.validation.spi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ValidationOutcome {
    private final boolean success;
    private final String code;    // e.g., CIF_FOUND, NOT_FOUND, WLF_FAIL, etc.
    private final String message;
    public static ValidationOutcome ok(String code) { return new ValidationOutcome(true, code, null); }
    public static ValidationOutcome fail(String code, String message) { return new ValidationOutcome(false, code, message); }
}


