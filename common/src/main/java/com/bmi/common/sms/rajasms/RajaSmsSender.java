package com.bmi.common.sms.rajasms;

import com.bmi.common.sms.SmsSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.asynchttpclient.AsyncHttpClient;
import org.asynchttpclient.Dsl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
public class RajaSmsSender implements SmsSender {

    private final RajaSmsProperties rajaSmsProperties;

    private final AsyncHttpClient asyncHttpClient = Dsl.asyncHttpClient();

    @Override
    public void send(String phoneNumber, String message) {
        asyncHttpClient.preparePost(rajaSmsProperties.getApiUrl())
            .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .addQueryParam("username", rajaSmsProperties.getBrandName())
            .addQueryParam("key", rajaSmsProperties.getApiKey())
            .addQueryParam("number", phoneNumber)
            .addQueryParam("message", message)
            .execute();
        log.info("[RAJASMS] Send message to: {} , msg: {}", phoneNumber, message);
    }
}
