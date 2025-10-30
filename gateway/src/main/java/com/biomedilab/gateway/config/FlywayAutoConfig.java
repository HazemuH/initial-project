package com.biomedilab.gateway.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration to disable default Flyway auto-configuration
 * and ensure our custom FlywayConfig takes precedence.
 */
@Configuration
@EnableAutoConfiguration(exclude = {FlywayAutoConfiguration.class})
public class FlywayAutoConfig {
    // This class disables the default Flyway auto-configuration
    // so our custom FlywayConfig can handle PostgreSQL 16 compatibility
} 