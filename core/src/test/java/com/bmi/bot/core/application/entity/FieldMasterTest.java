package com.bmi.bot.core.application.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for FieldMaster entity
 */
@DisplayName("FieldMaster Entity Tests")
class FieldMasterTest {

    private FieldMaster fieldMaster;
    private Product product;
    private MasterDataSource masterDataSource;

    @BeforeEach
    void setUp() {
        fieldMaster = new FieldMaster();
        product = new Product();
        product.setId("product-123");
        product.setName("Personal Loan");
        
        masterDataSource = new MasterDataSource();
        masterDataSource.setId("master-123");
        masterDataSource.setSourceName("Province List");
    }

    @Test
    @DisplayName("Should create FieldMaster with default values")
    void shouldCreateFieldMasterWithDefaults() {
        // Then
        assertThat(fieldMaster.getIsMandatory()).isFalse();
        assertThat(fieldMaster.getCustomerVisible()).isTrue();
        assertThat(fieldMaster.getAdminVisible()).isTrue();
        assertThat(fieldMaster.getAdminCanRevise()).isFalse();
        assertThat(fieldMaster.getCustomerRevisionRequired()).isTrue();
        assertThat(fieldMaster.getIsSensitiveData()).isFalse();
        assertThat(fieldMaster.getSensitivityLevel()).isEqualTo(FieldMaster.SensitivityLevel.INTERNAL);
    }

    @Test
    @DisplayName("Should set and get all FieldMaster properties")
    void shouldSetAndGetAllProperties() {
        // Given
        String id = "field-123";
        String fieldName = "fullName";
        String fieldCategory = "personal_info";
        String description = "Customer full name";
        String conditionalMandatory = "{\"condition\": \"productType == 'PL'\"}";
        String masterDataParams = "{\"region\": \"ID\"}";
        Integer customerStepNumber = 1;
        Integer customerDisplayOrder = 10;
        String customerSection = "basic_info";
        Integer adminStepNumber = 1;
        Integer adminDisplayOrder = 5;
        String adminSection = "verification";
        String fieldConfig = "{\"validators\": {\"required\": true, \"minLength\": 2}}";
        String dependencyRules = "{\"showIf\": {\"maritalStatus\": \"married\"}}";

        // When
        fieldMaster.setId(id);
        fieldMaster.setProduct(product);
        fieldMaster.setFieldName(fieldName);
        fieldMaster.setFieldType(FieldMaster.FieldType.TEXT);
        fieldMaster.setFieldCategory(fieldCategory);
        fieldMaster.setDescription(description);
        fieldMaster.setIsMandatory(true);
        fieldMaster.setConditionalMandatory(conditionalMandatory);
        fieldMaster.setMasterDataSource(masterDataSource);
        fieldMaster.setMasterDataParams(masterDataParams);
        fieldMaster.setCustomerStepNumber(customerStepNumber);
        fieldMaster.setCustomerDisplayOrder(customerDisplayOrder);
        fieldMaster.setCustomerSection(customerSection);
        fieldMaster.setCustomerVisible(false);
        fieldMaster.setAdminStepNumber(adminStepNumber);
        fieldMaster.setAdminDisplayOrder(adminDisplayOrder);
        fieldMaster.setAdminSection(adminSection);
        fieldMaster.setAdminVisible(false);
        fieldMaster.setAdminCanRevise(true);
        fieldMaster.setCustomerRevisionRequired(false);
        fieldMaster.setIsSensitiveData(true);
        fieldMaster.setSensitivityLevel(FieldMaster.SensitivityLevel.CONFIDENTIAL);
        fieldMaster.setFieldConfig(fieldConfig);
        fieldMaster.setDependencyRules(dependencyRules);

        // Then
        assertThat(fieldMaster.getId()).isEqualTo(id);
        assertThat(fieldMaster.getProduct()).isEqualTo(product);
        assertThat(fieldMaster.getFieldName()).isEqualTo(fieldName);
        assertThat(fieldMaster.getFieldType()).isEqualTo(FieldMaster.FieldType.TEXT);
        assertThat(fieldMaster.getFieldCategory()).isEqualTo(fieldCategory);
        assertThat(fieldMaster.getDescription()).isEqualTo(description);
        assertThat(fieldMaster.getIsMandatory()).isTrue();
        assertThat(fieldMaster.getConditionalMandatory()).isEqualTo(conditionalMandatory);
        assertThat(fieldMaster.getMasterDataSource()).isEqualTo(masterDataSource);
        assertThat(fieldMaster.getMasterDataParams()).isEqualTo(masterDataParams);
        assertThat(fieldMaster.getCustomerStepNumber()).isEqualTo(customerStepNumber);
        assertThat(fieldMaster.getCustomerDisplayOrder()).isEqualTo(customerDisplayOrder);
        assertThat(fieldMaster.getCustomerSection()).isEqualTo(customerSection);
        assertThat(fieldMaster.getCustomerVisible()).isFalse();
        assertThat(fieldMaster.getAdminStepNumber()).isEqualTo(adminStepNumber);
        assertThat(fieldMaster.getAdminDisplayOrder()).isEqualTo(adminDisplayOrder);
        assertThat(fieldMaster.getAdminSection()).isEqualTo(adminSection);
        assertThat(fieldMaster.getAdminVisible()).isFalse();
        assertThat(fieldMaster.getAdminCanRevise()).isTrue();
        assertThat(fieldMaster.getCustomerRevisionRequired()).isFalse();
        assertThat(fieldMaster.getIsSensitiveData()).isTrue();
        assertThat(fieldMaster.getSensitivityLevel()).isEqualTo(FieldMaster.SensitivityLevel.CONFIDENTIAL);
        assertThat(fieldMaster.getFieldConfig()).isEqualTo(fieldConfig);
        assertThat(fieldMaster.getDependencyRules()).isEqualTo(dependencyRules);
    }

    @Test
    @DisplayName("Should test all FieldType enum values")
    void shouldTestAllFieldTypes() {
        // Test all field types
        FieldMaster.FieldType[] fieldTypes = FieldMaster.FieldType.values();
        
        assertThat(fieldTypes).contains(
            FieldMaster.FieldType.TEXT,
            FieldMaster.FieldType.NUMBER,
            FieldMaster.FieldType.EMAIL,
            FieldMaster.FieldType.PHONE,
            FieldMaster.FieldType.DATE,
            FieldMaster.FieldType.DROPDOWN,
            FieldMaster.FieldType.SELECT,
            FieldMaster.FieldType.CHECKBOX,
            FieldMaster.FieldType.RADIO,
            FieldMaster.FieldType.TEXTAREA,
            FieldMaster.FieldType.FILE,
            FieldMaster.FieldType.CURRENCY,
            FieldMaster.FieldType.PERCENTAGE
        );
    }

    @Test
    @DisplayName("Should test all SensitivityLevel enum values")
    void shouldTestAllSensitivityLevels() {
        // Test all sensitivity levels
        FieldMaster.SensitivityLevel[] levels = FieldMaster.SensitivityLevel.values();
        
        assertThat(levels).contains(
            FieldMaster.SensitivityLevel.PUBLIC,
            FieldMaster.SensitivityLevel.INTERNAL,
            FieldMaster.SensitivityLevel.CONFIDENTIAL,
            FieldMaster.SensitivityLevel.RESTRICTED
        );
    }

    @Test
    @DisplayName("Should handle null JSON configurations")
    void shouldHandleNullJsonConfigurations() {
        // When
        fieldMaster.setConditionalMandatory(null);
        fieldMaster.setMasterDataParams(null);
        fieldMaster.setFieldConfig(null);
        fieldMaster.setDependencyRules(null);

        // Then
        assertThat(fieldMaster.getConditionalMandatory()).isNull();
        assertThat(fieldMaster.getMasterDataParams()).isNull();
        assertThat(fieldMaster.getFieldConfig()).isNull();
        assertThat(fieldMaster.getDependencyRules()).isNull();
    }
}
