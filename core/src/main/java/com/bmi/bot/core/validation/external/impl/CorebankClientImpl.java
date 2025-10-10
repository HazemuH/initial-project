package com.bmi.bot.core.validation.external.impl;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.validation.external.CorebankClient;
import com.bmi.bot.core.validation.spi.ValidationOutcome;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class CorebankClientImpl implements CorebankClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;

    @Value("${validation.corebank.url:https://10.23.29.8:7083/bmi/ccpl}")
    private String baseUrl;

    @Override
    public ValidationOutcome inquiryCifByCc(CustomerApplication app, String pan) {
        // try {
        //     HttpHeaders headers = new HttpHeaders();
        //     headers.setContentType(MediaType.APPLICATION_JSON);
        //     String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        //     Map<String, Object> payload = Map.of(
        //         "serviceName", "inquiryCIFbyCC",
        //         "traceNo", "000415",
        //         "reffNo", "200000000415",
        //         "localDateTime", now,
        //         "channelID", "6020",
        //         "terminalID", "W0012505",
        //         "agentID", " ",
        //         "PAN", pan
        //     );
        //     HttpEntity<Map<String, Object>> req = new HttpEntity<>(payload, headers);
        //     var resp = restTemplate.postForEntity(baseUrl, req, String.class);
        //     String body = resp.getBody();
        //     JsonNode node = objectMapper.readTree(body == null ? "{}" : body);
        //     // TODO: map actual response fields
        //     boolean found = node.path("cifFound").asBoolean(false);
        //     return found ? ValidationOutcome.ok("CIF_FOUND") : ValidationOutcome.ok("NOT_FOUND");
        // } catch (Exception e) {
        //     log.warn("corebank inquiry error: {}", e.getMessage());
        //     return ValidationOutcome.fail("COREBANK_ERROR", e.getMessage());
        // }
        // Temporarily disabled in dev: avoid external call; just log trigger and return NOT_FOUND
        log.info("[validation] Corebank inquiry disabled (dev). appNo={} pan={}", app.getApplicationNo(), pan);
        return ValidationOutcome.ok("NOT_FOUND");
    }
}


