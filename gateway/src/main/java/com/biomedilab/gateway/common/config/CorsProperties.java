package com.biomedilab.gateway.common.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@Validated
@ConfigurationProperties(prefix = "security.cors")
public class CorsProperties {

    private List<String> allowedOriginPatterns = new ArrayList<>();

    private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");

    private List<String> allowedHeaders = List.of("*");

    private List<String> exposedHeaders = List.of(
        "X-Total-Count",
        "X-Page-Number",
        "X-Page-Size",
        "X-Request-ID",
        "X-Correlation-ID"
    );

    private boolean allowCredentials = true;

    private long maxAgeSeconds = 3600;
}




