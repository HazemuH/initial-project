package com.biomedilab.core.common.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayUserClient {

    @Value("${gateway.base-url}")
    private String gatewayBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;

    public Optional<String> getSupervisorUserId(String userId) {
        try {
            String url = String.format("%s/internal/users/%s/supervisor", gatewayBaseUrl, userId);
            ResponseEntity<String> resp = restTemplate.getForEntity(url, String.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                return Optional.empty();
            }
            JsonNode root = objectMapper.readTree(resp.getBody());
            JsonNode data = root.get("data");
            if (data != null && data.has("supervisorUserId") && !data.get("supervisorUserId").isNull()) {
                String supId = data.get("supervisorUserId").asText();
                return (supId != null && !supId.isBlank()) ? Optional.of(supId) : Optional.empty();
            }
            return Optional.empty();
        } catch (Exception ex) {
            if (log.isWarnEnabled()) {
                log.warn("Failed to fetch supervisor for user {}: {}", userId, ex.getMessage());
            }
            return Optional.empty();
        }
    }
}


