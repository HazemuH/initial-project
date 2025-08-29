package com.bmi.common.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface CurrentTimestampService {

    Long getCurrentTimestamp();

    LocalDate getCurrentLocalDate();

    LocalDateTime getCurrentLocalDateTime();
}
