package com.bmi.bot.core.whistle.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WhistleCategory {
    FRAUD("Fraud"),
    PELANGGARAN_KODE_ETIK("Pelanggaran Kode Etik"),
    BENTURAN_KEPENTINGAN("Benturan Kepentingan"),
    PELANGGARAN_HUKUM("Pelanggaran Hukum"),
    LAINNYA("Lainnya");

    private final String label;

    WhistleCategory(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static WhistleCategory from(String value) {
        if (value == null) return null;
        String norm = value.trim();
        for (WhistleCategory c : values()) {
            if (c.name().equalsIgnoreCase(norm)) return c;
            if (c.label.equalsIgnoreCase(norm)) return c;
            // allow underscore/spaces normalization
            String nameUnderscore = c.name().replace('_', ' ');
            if (nameUnderscore.equalsIgnoreCase(norm)) return c;
        }
        throw new IllegalArgumentException("Unsupported category: " + value);
    }
}


