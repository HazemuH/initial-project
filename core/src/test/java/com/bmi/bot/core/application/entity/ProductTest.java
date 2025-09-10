package com.bmi.bot.core.application.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Product entity
 */
@DisplayName("Product Entity Tests")
class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    @DisplayName("Should create Product with default values")
    void shouldCreateProductWithDefaults() {
        // Then
        assertThat(product.getIsActive()).isTrue();
        assertThat(product.getId()).isNull();
        assertThat(product.getName()).isNull();
        assertThat(product.getCode()).isNull();
    }

    @Test
    @DisplayName("Should set and get all Product properties")
    void shouldSetAndGetAllProperties() {
        // Given
        String id = "product-123";
        String name = "Personal Loan";
        String code = "PL";
        String description = "Personal loan product for individual customers";
        String category = "LOAN";
        String configuration = "{\"minAmount\": 1000000, \"maxAmount\": 500000000}";

        // When
        product.setId(id);
        product.setName(name);
        product.setCode(code);
        product.setDescription(description);
        product.setCategory(category);
        product.setIsActive(false);
        product.setConfiguration(configuration);

        // Then
        assertThat(product.getId()).isEqualTo(id);
        assertThat(product.getName()).isEqualTo(name);
        assertThat(product.getCode()).isEqualTo(code);
        assertThat(product.getDescription()).isEqualTo(description);
        assertThat(product.getCategory()).isEqualTo(category);
        assertThat(product.getIsActive()).isFalse();
        assertThat(product.getConfiguration()).isEqualTo(configuration);
    }

    @Test
    @DisplayName("Should handle null configuration")
    void shouldHandleNullConfiguration() {
        // When
        product.setConfiguration(null);

        // Then
        assertThat(product.getConfiguration()).isNull();
    }

    @Test
    @DisplayName("Should handle empty configuration")
    void shouldHandleEmptyConfiguration() {
        // When
        product.setConfiguration("");

        // Then
        assertThat(product.getConfiguration()).isEmpty();
    }

    @Test
    @DisplayName("Should inherit BaseEntity properties")
    void shouldInheritBaseEntityProperties() {
        // Given
        String createdBy = "admin";
        String updatedBy = "admin2";

        // When
        product.setCreatedBy(createdBy);
        product.setUpdatedBy(updatedBy);

        // Then
        assertThat(product.getCreatedBy()).isEqualTo(createdBy);
        assertThat(product.getUpdatedBy()).isEqualTo(updatedBy);
    }
}
