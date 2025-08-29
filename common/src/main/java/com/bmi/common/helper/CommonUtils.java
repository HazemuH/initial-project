package com.bmi.common.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.function.Function;

import static com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES;
import static java.util.Locale.ENGLISH;

@Slf4j
public final class CommonUtils {

    private static final int DIGIT_REVEALED = 4;
    private static final String DEFAULT_PHONE_PREFIX = "+62";
    private static final char PLUS = '+';
    private static final char ZERO = '0';

    private CommonUtils() {
    }

    public static ObjectMapper standardJsonMapper() {
        final ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        objectMapper.configure(FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }

    public static String generateAllCaps(final int length, final Function<String, Boolean> isExist) {
        String uid = RandomStringUtils.randomAlphanumeric(length).toUpperCase(ENGLISH);
        while (isExist.apply(uid)) {
            uid = RandomStringUtils.randomAlphanumeric(length).toUpperCase(ENGLISH);
        }
        return uid;
    }

    @SuppressWarnings("PMD.UseStringBufferForStringAppends")
    public static String standardizePhone(final String input) {
        String phone = input.replaceAll("[^\\d]", "");
        if (phone.charAt(0) == ZERO) {
            phone = phone.replaceFirst("^0", DEFAULT_PHONE_PREFIX);
        }
        if (phone.charAt(0) != PLUS) {
            phone = PLUS + phone;
        }
        return phone;
    }

    public static String maskPhone(final String phone) {
        return "******" + phone.substring(Math.max(0, phone.length() - DIGIT_REVEALED));
    }
}
