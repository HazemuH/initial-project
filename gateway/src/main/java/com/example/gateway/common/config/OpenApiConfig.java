package com.example.gateway.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * OpenAPI Configuration for API Documentation
 */
@Configuration
public class OpenApiConfig {
    
    private static final String ENV_PRODUCTION = "production";
    private static final String URL_API_TEMPLATE = "https://www.template.com";
    private static final String URL_TOS = "https://www.template.com/api-terms";
    private static final String URL_API_PROD = "https://api.template.com";
    private static final String URL_API_STAG = "https://api-staging.template.com";
    private static final String URL_API_DEV = "https://api-dev.template.com";
    private static final String URL_LOCAL = "http://localhost:8080";
    
    @Value("${app.version:1.0.0}")
    private String appVersion;
    
    @Value("${app.environment:production}")
    private String environment;
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(apiInfo())
            .servers(getServers())
            .addSecurityItem(new SecurityRequirement()
                .addList("bearerAuth")
                .addList("basicAuth"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", createBearerAuthScheme())
                .addSecuritySchemes("basicAuth", createBasicAuthScheme()));
    }
    
    private Info apiInfo() {
        return new Info()
            .title("TEMPLATE API")
            .description("Enterprise-grade API for TEMPLATE services with comprehensive security features")
            .version(appVersion)
            .contact(new Contact()
                .name("Template IT Team")
                .email("it@template.com")
                .url(URL_API_TEMPLATE))
            .license(new License()
                .name("Proprietary")
                .url(URL_API_TEMPLATE + "/terms"))
            .termsOfService(URL_TOS);
    }
    
    private List<Server> getServers() {
        if (ENV_PRODUCTION.equalsIgnoreCase(environment)) {
            return Arrays.asList(
                new Server()
                    .url(URL_API_PROD)
                    .description("Production server"),
                new Server()
                    .url(URL_API_STAG)
                    .description("Staging server")
            );
        }
        return Arrays.asList(
            new Server()
                .url(URL_LOCAL)
                .description("Local development server"),
            new Server()
                .url(URL_API_DEV)
                .description("Development server")
        );
    }
    
    private SecurityScheme createBearerAuthScheme() {
        return new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("JWT token authentication");
    }
    
    private SecurityScheme createBasicAuthScheme() {
        return new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("basic")
            .description("Basic authentication for legacy endpoints");
    }
} 