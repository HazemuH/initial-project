package com.bmi.bot.core.whistle.service.impl;

import com.bmi.bot.core.whistle.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecaptchaServiceImpl implements CaptchaService {

    @Value("${captcha.recaptcha.secret:}")
    private String secret;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public boolean validate(String token, String remoteIp) {
        try {
            String url = "https://www.google.com/recaptcha/api/siteverify";
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("secret", secret);
            body.add("response", token);
            if (remoteIp != null) body.add("remoteip", remoteIp);
            ResponseEntity<Map> resp = restTemplate.postForEntity(url, body, Map.class);
            Object success = resp.getBody() != null ? resp.getBody().get("success") : null;
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            if (log.isWarnEnabled()) {
                log.warn("reCAPTCHA validation failed: {}", e.getMessage());
            }
            return false;
        }
    }
}
