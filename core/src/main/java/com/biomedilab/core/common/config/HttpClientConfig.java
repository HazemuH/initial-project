package com.biomedilab.core.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class HttpClientConfig {

    @Bean(name = "internalRestTemplate")
    public RestTemplate internalRestTemplate(
            @Value("${internal.gateway.http.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${internal.gateway.http.read-timeout-ms:5000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }

    @Bean(name = "externalRestTemplate")
    public RestTemplate externalRestTemplate(
            @Value("${validation.http.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${validation.http.read-timeout-ms:10000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }
}


