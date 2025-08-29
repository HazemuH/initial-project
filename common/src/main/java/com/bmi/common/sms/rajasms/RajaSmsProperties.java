package com.bmi.common.sms.rajasms;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class RajaSmsProperties {

    @Value("${sms.vendor.rajasms.api-key}")
    private String apiKey;

    @Value("${sms.vendor.rajasms.api-url}")
    private String apiUrl;

    @Value("${sms.vendor.rajasms.brand-name}")
    private String brandName;

    // Manual getters since Lombok @Getter is not working
    public String getApiKey() {
        return apiKey;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getBrandName() {
        return brandName;
    }
}
