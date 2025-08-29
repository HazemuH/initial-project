package com.bmi.common.service.impl;

import com.bmi.common.service.CurrentDateService;

import java.time.LocalDate;

public class CurrentDateServiceImpl implements CurrentDateService {

    @Override
    public LocalDate getCurrentDate() {
        return LocalDate.now();
    }
}
