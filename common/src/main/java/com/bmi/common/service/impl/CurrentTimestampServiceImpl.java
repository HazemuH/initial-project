package com.bmi.common.service.impl;

import com.bmi.common.service.CurrentTimestampService;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CurrentTimestampServiceImpl implements CurrentTimestampService {

    @Override
    public Long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    @Override
    public LocalDate getCurrentLocalDate() {
        return LocalDate.now();
    }

    @Override
    public LocalDateTime getCurrentLocalDateTime() {
        return LocalDateTime.now();
    }
}