package com.bmi.bot.core.common.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UtilityEmailClient {

    @Value("${utility.base-url}")
    private String utilityBaseUrl;

    private final RestTemplate restTemplate;

    public void sendEmail(String[] to, String[] cc, String[] bcc, String subject, String template, Map<String, Object> data) {
        try {
            String url = utilityBaseUrl + "/utility/notify/email";
            Map<String, Object> body = new HashMap<>();
            body.put("to", to);
            body.put("cc", cc);
            body.put("bcc", bcc);
            body.put("subject", subject);
            body.put("template", template);
            body.put("data", data);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Void> resp = restTemplate.postForEntity(url, entity, Void.class);
            if (!resp.getStatusCode().is2xxSuccessful()) {
                log.warn("Utility email returned status: {}", resp.getStatusCode());
            }
        } catch (Exception ex) {
            log.error("Failed to send email via Utility: {}", ex.getMessage());
        }
    }
}


