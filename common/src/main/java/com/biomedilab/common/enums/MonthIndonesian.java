package com.biomedilab.common.enums;

import java.util.HashMap;
import java.util.Map;

public enum MonthIndonesian {
    JAN(1, "Januari"), FEB(2, "Februari"), MAR(3, "Maret"), APR(4, "April"), MAY(5, "Mei"), JUN(6,
        "Juni"), JUL(7, "Juli"), AUG(8, "Agustus"), SEP(9, "September"), OCT(10, "Oktober"), NOV(11,
        "November"), DEC(12, "Desember");

    private static final Map<Integer, MonthIndonesian> MONTH_IDN_MAP = new HashMap<>();

    static {
        for (MonthIndonesian m : values()) {
            MONTH_IDN_MAP.put(m.getMonthNumber(), m);
        }
    }

    private final String nameIdn;
    private final int monthNumber;

    MonthIndonesian(int monthNumber, String nameIdn) {
        this.monthNumber = monthNumber;
        this.nameIdn = nameIdn;
    }

    public static MonthIndonesian getMonthIndonesian(int nth) {
        MonthIndonesian m = MONTH_IDN_MAP.get(nth);
        if (m == null) {
            throw new IllegalArgumentException("Month number should be between 1-12.");
        }
        return m;
    }

    public int getMonthNumber() {
        return monthNumber;
    }

    public String getIdnName() {
        return nameIdn;
    }

}
