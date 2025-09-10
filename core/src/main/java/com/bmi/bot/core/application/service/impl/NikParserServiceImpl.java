package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.service.NikParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NikParserServiceImpl implements NikParserService {

    @Override
    public Map<String, Object> parseNik(String nik) {
        Map<String, Object> result = new HashMap<>();
        if (nik == null || nik.length() < 16) {
            return result;
        }
        try {
            String provinceCode = nik.substring(0, 2);
            String cityCode = nik.substring(2, 4);
            String districtCode = nik.substring(4, 6);
            String birth = nik.substring(6, 12);
            int day = Integer.parseInt(birth.substring(0, 2));
            boolean female = day > 40;
            if (female) day -= 40;
            int month = Integer.parseInt(birth.substring(2, 4));
            int year = Integer.parseInt(birth.substring(4, 6));
            int fullYear = year >= 0 && year <= 24 ? 2000 + year : 1900 + year;
            LocalDate dob = LocalDate.of(fullYear, month, day);

            result.put("provinceCode", provinceCode);
            result.put("cityCode", cityCode);
            result.put("districtCode", districtCode);
            result.put("dateOfBirth", dob.format(DateTimeFormatter.ISO_DATE));
            result.put("gender", female ? "FEMALE" : "MALE");
        } catch (Exception ex) {
            log.warn("Failed to parse NIK: {} - {}", nik, ex.getMessage());
        }
        return result;
    }
}


