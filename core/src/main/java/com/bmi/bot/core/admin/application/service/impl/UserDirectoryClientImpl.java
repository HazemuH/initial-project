package com.bmi.bot.core.admin.application.service.impl;

import com.bmi.bot.core.admin.application.service.UserDirectoryClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class UserDirectoryClientImpl implements UserDirectoryClient {

    @Qualifier("internalRestTemplate")
    private final RestTemplate restTemplate;
    @Value("${gateway.base-url:http://localhost:8080}")
    private String gatewayBaseUrl;
    @Value("${internal.gateway.service-token:}")
    private String serviceToken;

    @Override
    public String getSupervisorUsername(String username) {
        try {
            var url = gatewayBaseUrl + "/internal/users/by-username/" + URLEncoder.encode(username, StandardCharsets.UTF_8) + "/supervisor";
            HttpHeaders headers = new HttpHeaders();
            if (serviceToken != null && !serviceToken.isBlank()) {
                headers.set("Authorization", "Bearer " + serviceToken);
            }
            HttpEntity<Void> req = new HttpEntity<>(headers);
            var resp = restTemplate.exchange(url, HttpMethod.GET, req, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return null;
            Object dataObj = ((Map<?, ?>) resp.getBody()).get("data");
            if (!(dataObj instanceof Map)) return null;
            Object sup = ((Map<?, ?>) dataObj).get("supervisorUsername");
            return sup == null ? null : String.valueOf(sup);
        } catch (Exception e) {
            return null;
        }
    }
}


