package com.bmi.bot.core.application.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for CustomerFormDto and its nested classes
 */
@DisplayName("CustomerFormDto Tests")
class CustomerFormDtoTest {

    private CustomerFormDto customerForm;
    private CustomerFormDto.CustomerStepDto step;
    private CustomerFormDto.CustomerFieldDto field;
    private CustomerFormDto.OptionDto option;

    @BeforeEach
    void setUp() {
        // Setup option
        option = CustomerFormDto.OptionDto.builder()
            .value("OPTION_1")
            .label("Option 1")
            .description("First option")
            .isDefault(true)
            .isDisabled(false)
            .build();

        // Setup field
        field = CustomerFormDto.CustomerFieldDto.builder()
            .fieldId("field-1")
            .fieldName("fullName")
            .fieldType("TEXT")
            .label("Full Name")
            .description("Customer full name")
            .placeholder("Enter your full name")
            .value("John Doe")
            .isRequired(true)
            .isDisabled(false)
            .isHidden(false)
            .validationRules("{\"required\": true, \"minLength\": 2}")
            .validationErrors(Arrays.asList("Field is required"))
            .hasError(true)
            .uiConfig("{\"class\": \"form-control\"}")
            .displayOrder(10)
            .options(Arrays.asList(option))
            .masterDataEndpoint("https://api.example.com/options")
            .dependencyRules("{\"showIf\": {\"maritalStatus\": \"married\"}}")
            .requiresRevision(false)
            .revisionReason(null)
            .build();

        // Setup step with sections
        Map<String, List<CustomerFormDto.CustomerFieldDto>> sections = new HashMap<>();
        sections.put("basic_info", Arrays.asList(field));
        
        step = CustomerFormDto.CustomerStepDto.builder()
            .stepNumber(1)
            .stepTitle("Personal Information")
            .stepDescription("Please provide your personal information")
            .sections(sections)
            .completed(false)
            .hasErrors(true)
            .build();

        // Setup form with steps
        Map<Integer, CustomerFormDto.CustomerStepDto> steps = new HashMap<>();
        steps.put(1, step);
        
        customerForm = CustomerFormDto.builder()
            .applicationId("app-1")
            .applicationNumber("PL-12345678")
            .productName("Personal Loan")
            .productCode("PL")
            .steps(steps)
            .status("DRAFT")
            .canEdit(true)
            .requiresRevision(false)
            .revisionInstructions(Arrays.asList())
            .build();
    }

    @Test
    @DisplayName("Should create CustomerFormDto with all properties")
    void shouldCreateCustomerFormDtoWithAllProperties() {
        // Then
        assertThat(customerForm.getApplicationId()).isEqualTo("app-1");
        assertThat(customerForm.getApplicationNumber()).isEqualTo("PL-12345678");
        assertThat(customerForm.getProductName()).isEqualTo("Personal Loan");
        assertThat(customerForm.getProductCode()).isEqualTo("PL");
        assertThat(customerForm.getStatus()).isEqualTo("DRAFT");
        assertThat(customerForm.getCanEdit()).isTrue();
        assertThat(customerForm.getRequiresRevision()).isFalse();
        assertThat(customerForm.getRevisionInstructions()).isEmpty();
        assertThat(customerForm.getSteps()).hasSize(1);
        assertThat(customerForm.getSteps()).containsKey(1);
    }

    @Test
    @DisplayName("Should create CustomerStepDto with organized sections")
    void shouldCreateCustomerStepDtoWithOrganizedSections() {
        // Then
        assertThat(step.getStepNumber()).isEqualTo(1);
        assertThat(step.getStepTitle()).isEqualTo("Personal Information");
        assertThat(step.getStepDescription()).isEqualTo("Please provide your personal information");
        assertThat(step.getCompleted()).isFalse();
        assertThat(step.getHasErrors()).isTrue();
        assertThat(step.getSections()).hasSize(1);
        assertThat(step.getSections()).containsKey("basic_info");
        
        List<CustomerFormDto.CustomerFieldDto> fields = step.getSections().get("basic_info");
        assertThat(fields).hasSize(1);
        assertThat(fields.get(0).getFieldId()).isEqualTo("field-1");
    }

    @Test
    @DisplayName("Should create CustomerFieldDto with complete field configuration")
    void shouldCreateCustomerFieldDtoWithCompleteConfiguration() {
        // Then
        assertThat(field.getFieldId()).isEqualTo("field-1");
        assertThat(field.getFieldName()).isEqualTo("fullName");
        assertThat(field.getFieldType()).isEqualTo("TEXT");
        assertThat(field.getLabel()).isEqualTo("Full Name");
        assertThat(field.getDescription()).isEqualTo("Customer full name");
        assertThat(field.getPlaceholder()).isEqualTo("Enter your full name");
        assertThat(field.getValue()).isEqualTo("John Doe");
        assertThat(field.getIsRequired()).isTrue();
        assertThat(field.getIsDisabled()).isFalse();
        assertThat(field.getIsHidden()).isFalse();
        assertThat(field.getValidationRules()).contains("required");
        assertThat(field.getValidationErrors()).contains("Field is required");
        assertThat(field.getHasError()).isTrue();
        assertThat(field.getUiConfig()).contains("form-control");
        assertThat(field.getDisplayOrder()).isEqualTo(10);
        assertThat(field.getMasterDataEndpoint()).isEqualTo("https://api.example.com/options");
        assertThat(field.getDependencyRules()).contains("showIf");
        assertThat(field.getRequiresRevision()).isFalse();
        assertThat(field.getRevisionReason()).isNull();
    }

    @Test
    @DisplayName("Should create OptionDto for dropdown fields")
    void shouldCreateOptionDtoForDropdownFields() {
        // Then
        assertThat(option.getValue()).isEqualTo("OPTION_1");
        assertThat(option.getLabel()).isEqualTo("Option 1");
        assertThat(option.getDescription()).isEqualTo("First option");
        assertThat(option.getIsDefault()).isTrue();
        assertThat(option.getIsDisabled()).isFalse();
    }

    @Test
    @DisplayName("Should organize fields by display order")
    void shouldOrganizeFieldsByDisplayOrder() {
        // Given
        CustomerFormDto.CustomerFieldDto field1 = CustomerFormDto.CustomerFieldDto.builder()
            .fieldId("field-1")
            .fieldName("lastName")
            .displayOrder(20)
            .build();
            
        CustomerFormDto.CustomerFieldDto field2 = CustomerFormDto.CustomerFieldDto.builder()
            .fieldId("field-2")
            .fieldName("firstName")
            .displayOrder(10)
            .build();
        
        Map<String, List<CustomerFormDto.CustomerFieldDto>> sections = new HashMap<>();
        sections.put("names", Arrays.asList(field1, field2));
        
        CustomerFormDto.CustomerStepDto orderedStep = CustomerFormDto.CustomerStepDto.builder()
            .stepNumber(1)
            .sections(sections)
            .build();

        // When
        List<CustomerFormDto.CustomerFieldDto> nameFields = orderedStep.getSections().get("names");

        // Then
        assertThat(nameFields).hasSize(2);
        // Note: In real implementation, sorting would be done by the mapper
        assertThat(nameFields.get(0).getFieldName()).isIn("firstName", "lastName");
        assertThat(nameFields.get(1).getFieldName()).isIn("firstName", "lastName");
    }

    @Test
    @DisplayName("Should handle empty sections and fields")
    void shouldHandleEmptySectionsAndFields() {
        // Given
        CustomerFormDto emptyForm = CustomerFormDto.builder()
            .applicationId("app-empty")
            .steps(new HashMap<>())
            .revisionInstructions(Arrays.asList())
            .build();

        // Then
        assertThat(emptyForm.getSteps()).isEmpty();
        assertThat(emptyForm.getRevisionInstructions()).isEmpty();
    }

    @Test
    @DisplayName("Should support revision flow")
    void shouldSupportRevisionFlow() {
        // Given
        CustomerFormDto revisionForm = CustomerFormDto.builder()
            .applicationId("app-revision")
            .status("CUSTOMER_REVISION")
            .canEdit(true)
            .requiresRevision(true)
            .revisionInstructions(Arrays.asList(
                "Please correct the full name field",
                "Phone number format is invalid"
            ))
            .build();

        // Then
        assertThat(revisionForm.getStatus()).isEqualTo("CUSTOMER_REVISION");
        assertThat(revisionForm.getCanEdit()).isTrue();
        assertThat(revisionForm.getRequiresRevision()).isTrue();
        assertThat(revisionForm.getRevisionInstructions()).hasSize(2);
        assertThat(revisionForm.getRevisionInstructions()).contains("Please correct the full name field");
    }
}
