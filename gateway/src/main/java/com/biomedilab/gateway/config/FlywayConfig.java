package com.biomedilab.gateway.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom Flyway configuration to ensure PostgreSQL 16 compatibility
 * and proper database type detection.
 */
@Configuration
@Profile("!test")
public class FlywayConfig {

    private static final Logger logger = LoggerFactory.getLogger(FlywayConfig.class);
    
    private final Environment environment;
    private final DataSource dataSource;

    public FlywayConfig(Environment environment, DataSource dataSource) {
        this.environment = environment;
        this.dataSource = dataSource;
    }

    @Bean
    @Primary
    public Flyway flyway() {
        try {
            logger.info("Configuring Flyway for PostgreSQL 16 compatibility...");
            
            FluentConfiguration configuration = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:db/migration/DDL", "classpath:db/migration/DML", "classpath:db/migration/Repeatable")
                    .table("flyway_schema_history")
                    .baselineOnMigrate(true)
                    .validateOnMigrate(true)
                    .outOfOrder(false)
                    .cleanDisabled(true)
                    .cleanOnValidationError(false)
                    .encoding("UTF-8")
                    .detectEncoding(true)
                    .sqlMigrationPrefix("V")
                    .sqlMigrationSeparator("__")
                    .sqlMigrationSuffixes(".sql")
                    .baselineVersion("0")
                    .baselineDescription("Initial baseline")
                    .mixed(false)
                    .group(false)
                    .placeholders(createPlaceholders());

            // Explicitly set PostgreSQL database type for version 16 compatibility
            if (isPostgreSQL()) {
                logger.info("Detected PostgreSQL database, configuring for version 16 compatibility...");
                // PostgreSQL 16 compatibility is handled automatically by Flyway
                // No need to set database type or version explicitly
            }

            logger.info("Flyway configuration completed successfully");
            return configuration.load();
        } catch (Exception e) {
            logger.error("Failed to configure Flyway for PostgreSQL 16", e);
            throw new RuntimeException("Failed to configure Flyway for PostgreSQL 16", e);
        }
    }

    @Bean
    public FlywayMigrationInitializer flywayInitializer(Flyway flyway) {
        return new FlywayMigrationInitializer(flyway, f -> {
            try {
                logger.info("Starting Flyway migration...");
                f.migrate();
                logger.info("Flyway migration completed successfully");
            } catch (Exception e) {
                logger.error("Flyway migration failed", e);
                throw new RuntimeException("Flyway migration failed", e);
            }
        });
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    private Map<String, String> createPlaceholders() {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("superadmin.id", environment.getProperty("flyway.placeholders.superadmin.id", "superadmin-001"));
        placeholders.put("superadmin.username", environment.getProperty("flyway.placeholders.superadmin.username", "superadmin"));
        placeholders.put("superadmin.email", environment.getProperty("flyway.placeholders.superadmin.email", "superadmin@biomedilab.co.id"));
        placeholders.put("superadmin.full_name", environment.getProperty("flyway.placeholders.superadmin.full_name", "System Super Administrator"));
        placeholders.put("superadmin.password_hash", environment.getProperty("flyway.placeholders.superadmin.password_hash", "$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KqKqKq"));
        return placeholders;
    }

    private boolean isPostgreSQL() {
        try {
            String url = environment.getProperty("spring.datasource.url", "");
            return url.contains("postgresql") || url.contains("postgres");
        } catch (Exception e) {
            // Fallback to default PostgreSQL configuration
            return true;
        }
    }
} 