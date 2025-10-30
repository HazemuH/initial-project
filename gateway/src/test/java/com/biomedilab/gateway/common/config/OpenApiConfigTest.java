package com.biomedilab.gateway.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for OpenApiConfig
 */
@ExtendWith(MockitoExtension.class)
class OpenApiConfigTest {

    private OpenApiConfig openApiConfig;

    @BeforeEach
    void setUp() {
        openApiConfig = new OpenApiConfig();
    }

    @Test
    @DisplayName("Should create OpenAPI with default configuration")
    void testCustomOpenAPIWithDefaults() {
        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getServers()).isNotNull();
        assertThat(openAPI.getComponents()).isNotNull();
        assertThat(openAPI.getSecurity()).isNotNull();
        assertThat(openAPI.getSecurity()).hasSize(1);
        
        // Check security schemes
        assertThat(openAPI.getComponents().getSecuritySchemes()).containsKey("bearerAuth");
        assertThat(openAPI.getComponents().getSecuritySchemes()).containsKey("basicAuth");
    }

    @Test
    @DisplayName("Should create OpenAPI with custom version")
    void testCustomOpenAPIWithCustomVersion() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "appVersion", "2.0.0");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo("2.0.0");
    }

    @Test
    @DisplayName("Should create OpenAPI with custom environment")
    void testCustomOpenAPIWithCustomEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "staging");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        // Environment is used in server configuration
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with production environment")
    void testCustomOpenAPIWithProductionEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "production");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with development environment")
    void testCustomOpenAPIWithDevelopmentEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "development");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with test environment")
    void testCustomOpenAPIWithTestEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "test");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with staging environment")
    void testCustomOpenAPIWithStagingEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "staging");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with unknown environment")
    void testCustomOpenAPIWithUnknownEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "unknown");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with null environment")
    void testCustomOpenAPIWithNullEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", null);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with null version")
    void testCustomOpenAPIWithNullVersion() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "appVersion", null);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isNull(); // When set to null, it will be null
    }

    @Test
    @DisplayName("Should create OpenAPI with empty version")
    void testCustomOpenAPIWithEmptyVersion() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "appVersion", "");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(""); // Empty string
    }

    @Test
    @DisplayName("Should create OpenAPI with empty environment")
    void testCustomOpenAPIWithEmptyEnvironment() {
        // Given
        ReflectionTestUtils.setField(openApiConfig, "environment", "");

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with very long version")
    void testCustomOpenAPIWithLongVersion() {
        // Given
        String longVersion = "1.0.0-alpha.1+build.1234567890.abcdefghijklmnopqrstuvwxyz";
        ReflectionTestUtils.setField(openApiConfig, "appVersion", longVersion);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(longVersion);
    }

    @Test
    @DisplayName("Should create OpenAPI with very long environment")
    void testCustomOpenAPIWithLongEnvironment() {
        // Given
        String longEnvironment = "very-long-environment-name-that-exceeds-normal-lengths";
        ReflectionTestUtils.setField(openApiConfig, "environment", longEnvironment);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with special characters in version")
    void testCustomOpenAPIWithSpecialCharactersInVersion() {
        // Given
        String specialVersion = "1.0.0-beta+exp.sha.5114f85";
        ReflectionTestUtils.setField(openApiConfig, "appVersion", specialVersion);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(specialVersion);
    }

    @Test
    @DisplayName("Should create OpenAPI with special characters in environment")
    void testCustomOpenAPIWithSpecialCharactersInEnvironment() {
        // Given
        String specialEnvironment = "test-env_123";
        ReflectionTestUtils.setField(openApiConfig, "environment", specialEnvironment);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with unicode characters in version")
    void testCustomOpenAPIWithUnicodeCharactersInVersion() {
        // Given
        String unicodeVersion = "1.0.0-世界";
        ReflectionTestUtils.setField(openApiConfig, "appVersion", unicodeVersion);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(unicodeVersion);
    }

    @Test
    @DisplayName("Should create OpenAPI with unicode characters in environment")
    void testCustomOpenAPIWithUnicodeCharactersInEnvironment() {
        // Given
        String unicodeEnvironment = "test-世界";
        ReflectionTestUtils.setField(openApiConfig, "environment", unicodeEnvironment);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with numeric version")
    void testCustomOpenAPIWithNumericVersion() {
        // Given
        String numericVersion = "123";
        ReflectionTestUtils.setField(openApiConfig, "appVersion", numericVersion);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(numericVersion);
    }

    @Test
    @DisplayName("Should create OpenAPI with numeric environment")
    void testCustomOpenAPIWithNumericEnvironment() {
        // Given
        String numericEnvironment = "123";
        ReflectionTestUtils.setField(openApiConfig, "environment", numericEnvironment);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }

    @Test
    @DisplayName("Should create OpenAPI with whitespace in version")
    void testCustomOpenAPIWithWhitespaceInVersion() {
        // Given
        String whitespaceVersion = " 1.0.0 ";
        ReflectionTestUtils.setField(openApiConfig, "appVersion", whitespaceVersion);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        Info info = openAPI.getInfo();
        assertThat(info.getVersion()).isEqualTo(whitespaceVersion);
    }

    @Test
    @DisplayName("Should create OpenAPI with whitespace in environment")
    void testCustomOpenAPIWithWhitespaceInEnvironment() {
        // Given
        String whitespaceEnvironment = " test ";
        ReflectionTestUtils.setField(openApiConfig, "environment", whitespaceEnvironment);

        // When
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getServers()).isNotEmpty();
    }
} 