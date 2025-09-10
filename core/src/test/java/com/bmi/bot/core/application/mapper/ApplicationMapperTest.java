package com.bmi.bot.core.application.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.bmi.bot.core.application.dto.AdminReviewDto;
import com.bmi.bot.core.application.dto.ApplicationDto;
import com.bmi.bot.core.application.dto.ApplicationFieldDataDto;
import com.bmi.bot.core.application.dto.CustomerFormDto;
import com.bmi.bot.core.application.dto.FieldMasterDto;
import com.bmi.bot.core.application.dto.MasterDataSourceDto;
import com.bmi.bot.core.application.dto.ProductDto;
import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.ApplicationFieldData;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.entity.MasterDataSource;
import com.bmi.bot.core.application.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for ApplicationMapper
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationMapper Tests")
class ApplicationMapperTest {

    @InjectMocks
    private ApplicationMapper applicationMapper;

    private Product product;
    private MasterDataSource masterDataSource;
    private FieldMaster fieldMaster;
    private Application application;
    private ApplicationFieldData fieldData;

    @BeforeEach
    void setUp() {
        // Setup Product
        product = new Product();
        product.setId("product-1");
        product.setName("Personal Loan");
        product.setCode("PL");
        product.setDescription("Personal loan for individuals");
        product.setCategory("LOAN");
        product.setIsActive(true);
        product.setCreatedBy("admin");
        product.setCreatedAt(LocalDateTime.now());

        // Setup MasterDataSource
        masterDataSource = new MasterDataSource();
        masterDataSource.setId("master-1");
        masterDataSource.setSourceName("Province List");
        masterDataSource.setEndpointUrl("https://api.example.com/provinces");
        masterDataSource.setEndpointMethod(MasterDataSource.EndpointMethod.GET);
        masterDataSource.setCacheEnabled(true);
        masterDataSource.setIsActive(true);

        // Setup FieldMaster
        fieldMaster = new FieldMaster();
        fieldMaster.setId("field-1");
        fieldMaster.setProduct(product);
        fieldMaster.setFieldName("fullName");
        fieldMaster.setFieldType(FieldMaster.FieldType.TEXT);
        fieldMaster.setFieldCategory("personal_info");
        fieldMaster.setDescription("Customer full name");
        fieldMaster.setIsMandatory(true);
        fieldMaster.setMasterDataSource(masterDataSource);
        fieldMaster.setCustomerStepNumber(1);
        fieldMaster.setCustomerDisplayOrder(10);
        fieldMaster.setCustomerSection("basic_info");
        fieldMaster.setCustomerVisible(true);
        fieldMaster.setAdminStepNumber(1);
        fieldMaster.setAdminDisplayOrder(5);
        fieldMaster.setAdminSection("verification");
        fieldMaster.setAdminVisible(true);
        fieldMaster.setAdminCanRevise(true);
        fieldMaster.setIsSensitiveData(false);
        fieldMaster.setSensitivityLevel(FieldMaster.SensitivityLevel.INTERNAL);

        // Setup Application
        application = new Application();
        application.setId("app-1");
        application.setProduct(product);
        application.setApplicationNumber("PL-12345678");
        application.setApplicantId("customer-1");
        application.setStatus(Application.ApplicationStatus.DRAFT);
        application.setReviewLevel(Application.ReviewLevel.NONE);
        application.setPriority(Application.Priority.NORMAL);
        application.setCreatedBy("customer-1");
        application.setCreatedAt(LocalDateTime.now());

        // Setup ApplicationFieldData
        fieldData = new ApplicationFieldData();
        fieldData.setId("field-data-1");
        fieldData.setApplication(application);
        fieldData.setFieldMaster(fieldMaster);
        fieldData.setFieldValue("John Doe");
        fieldData.setFieldStatus(ApplicationFieldData.FieldStatus.VALID);
        fieldData.setApprovalLevel(ApplicationFieldData.ApprovalLevel.NONE);
        fieldData.setValidationPassed(true);
        fieldData.setAdminEdited(false);
    }

    @Test
    @DisplayName("Should map Product to ProductDto")
    void shouldMapProductToDto() {
        // When
        ProductDto result = applicationMapper.toProductDto(product);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(product.getId());
        assertThat(result.getName()).isEqualTo(product.getName());
        assertThat(result.getCode()).isEqualTo(product.getCode());
        assertThat(result.getDescription()).isEqualTo(product.getDescription());
        assertThat(result.getCategory()).isEqualTo(product.getCategory());
        assertThat(result.getIsActive()).isEqualTo(product.getIsActive());
        assertThat(result.getCreatedBy()).isEqualTo(product.getCreatedBy());
        assertThat(result.getCreatedAt()).isEqualTo(product.getCreatedAt());
    }

    @Test
    @DisplayName("Should return null when Product is null")
    void shouldReturnNullWhenProductIsNull() {
        // When
        ProductDto result = applicationMapper.toProductDto(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should map MasterDataSource to MasterDataSourceDto")
    void shouldMapMasterDataSourceToDto() {
        // When
        MasterDataSourceDto result = applicationMapper.toMasterDataSourceDto(masterDataSource);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(masterDataSource.getId());
        assertThat(result.getSourceName()).isEqualTo(masterDataSource.getSourceName());
        assertThat(result.getEndpointUrl()).isEqualTo(masterDataSource.getEndpointUrl());
        assertThat(result.getEndpointMethod()).isEqualTo(masterDataSource.getEndpointMethod());
        assertThat(result.getCacheEnabled()).isEqualTo(masterDataSource.getCacheEnabled());
        assertThat(result.getIsActive()).isEqualTo(masterDataSource.getIsActive());
    }

    @Test
    @DisplayName("Should map FieldMaster to FieldMasterDto with related data")
    void shouldMapFieldMasterToDtoWithRelatedData() {
        // When
        FieldMasterDto result = applicationMapper.toFieldMasterDto(fieldMaster);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(fieldMaster.getId());
        assertThat(result.getFieldName()).isEqualTo(fieldMaster.getFieldName());
        assertThat(result.getFieldType()).isEqualTo(fieldMaster.getFieldType());
        assertThat(result.getFieldCategory()).isEqualTo(fieldMaster.getFieldCategory());
        assertThat(result.getDescription()).isEqualTo(fieldMaster.getDescription());
        assertThat(result.getIsMandatory()).isEqualTo(fieldMaster.getIsMandatory());
        
        // Check product information is included
        assertThat(result.getProductId()).isEqualTo(product.getId());
        assertThat(result.getProductName()).isEqualTo(product.getName());
        assertThat(result.getProductCode()).isEqualTo(product.getCode());
        
        // Check master data source information is included
        assertThat(result.getMasterDataSourceId()).isEqualTo(masterDataSource.getId());
        assertThat(result.getMasterDataSourceName()).isEqualTo(masterDataSource.getSourceName());
        assertThat(result.getMasterDataSource()).isNotNull();
        assertThat(result.getMasterDataSource().getId()).isEqualTo(masterDataSource.getId());
        
        // Check customer view settings
        assertThat(result.getCustomerStepNumber()).isEqualTo(fieldMaster.getCustomerStepNumber());
        assertThat(result.getCustomerDisplayOrder()).isEqualTo(fieldMaster.getCustomerDisplayOrder());
        assertThat(result.getCustomerSection()).isEqualTo(fieldMaster.getCustomerSection());
        assertThat(result.getCustomerVisible()).isEqualTo(fieldMaster.getCustomerVisible());
        
        // Check admin view settings
        assertThat(result.getAdminStepNumber()).isEqualTo(fieldMaster.getAdminStepNumber());
        assertThat(result.getAdminDisplayOrder()).isEqualTo(fieldMaster.getAdminDisplayOrder());
        assertThat(result.getAdminSection()).isEqualTo(fieldMaster.getAdminSection());
        assertThat(result.getAdminVisible()).isEqualTo(fieldMaster.getAdminVisible());
        assertThat(result.getAdminCanRevise()).isEqualTo(fieldMaster.getAdminCanRevise());
        
        // Check security settings
        assertThat(result.getIsSensitiveData()).isEqualTo(fieldMaster.getIsSensitiveData());
        assertThat(result.getSensitivityLevel()).isEqualTo(fieldMaster.getSensitivityLevel());
    }

    @Test
    @DisplayName("Should map ApplicationFieldData to ApplicationFieldDataDto")
    void shouldMapApplicationFieldDataToDto() {
        // When
        ApplicationFieldDataDto result = applicationMapper.toApplicationFieldDataDto(fieldData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(fieldData.getId());
        assertThat(result.getApplicationId()).isEqualTo(application.getId());
        assertThat(result.getFieldMasterId()).isEqualTo(fieldMaster.getId());
        assertThat(result.getFieldValue()).isEqualTo(fieldData.getFieldValue());
        assertThat(result.getFieldStatus()).isEqualTo(fieldData.getFieldStatus());
        assertThat(result.getApprovalLevel()).isEqualTo(fieldData.getApprovalLevel());
        assertThat(result.getValidationPassed()).isEqualTo(fieldData.getValidationPassed());
        assertThat(result.getAdminEdited()).isEqualTo(fieldData.getAdminEdited());
        
        // Check embedded field master
        assertThat(result.getFieldMaster()).isNotNull();
        assertThat(result.getFieldMaster().getId()).isEqualTo(fieldMaster.getId());
    }

    @Test
    @DisplayName("Should map Application to ApplicationDto with field data")
    void shouldMapApplicationToDtoWithFieldData() {
        // Given
        List<ApplicationFieldData> fieldDataList = Arrays.asList(fieldData);

        // When
        ApplicationDto result = applicationMapper.toApplicationDto(application, fieldDataList);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(application.getId());
        assertThat(result.getApplicationNumber()).isEqualTo(application.getApplicationNumber());
        assertThat(result.getApplicantId()).isEqualTo(application.getApplicantId());
        assertThat(result.getStatus()).isEqualTo(application.getStatus());
        assertThat(result.getReviewLevel()).isEqualTo(application.getReviewLevel());
        assertThat(result.getPriority()).isEqualTo(application.getPriority());
        
        // Check product information is included
        assertThat(result.getProductId()).isEqualTo(product.getId());
        assertThat(result.getProductName()).isEqualTo(product.getName());
        assertThat(result.getProductCode()).isEqualTo(product.getCode());
        assertThat(result.getProduct()).isNotNull();
        assertThat(result.getProduct().getId()).isEqualTo(product.getId());
        
        // Check field data is included
        assertThat(result.getFieldData()).hasSize(1);
        assertThat(result.getFieldData().get(0).getId()).isEqualTo(fieldData.getId());
    }

    @Test
    @DisplayName("Should map to CustomerFormDto with organized steps")
    void shouldMapToCustomerFormDtoWithOrganizedSteps() {
        // Given
        List<ApplicationFieldData> fieldDataList = Arrays.asList(fieldData);

        // When
        CustomerFormDto result = applicationMapper.toCustomerFormDto(application, fieldDataList);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getApplicationId()).isEqualTo(application.getId());
        assertThat(result.getApplicationNumber()).isEqualTo(application.getApplicationNumber());
        assertThat(result.getProductName()).isEqualTo(product.getName());
        assertThat(result.getProductCode()).isEqualTo(product.getCode());
        assertThat(result.getStatus()).isEqualTo(application.getStatus().name());
        assertThat(result.getCanEdit()).isTrue(); // DRAFT status allows editing
        
        // Check steps organization
        assertThat(result.getSteps()).isNotNull();
        assertThat(result.getSteps()).containsKey(1); // customerStepNumber = 1
        
        CustomerFormDto.CustomerStepDto step1 = result.getSteps().get(1);
        assertThat(step1).isNotNull();
        assertThat(step1.getStepNumber()).isEqualTo(1);
        assertThat(step1.getSections()).containsKey("basic_info");
        
        List<CustomerFormDto.CustomerFieldDto> fields = step1.getSections().get("basic_info");
        assertThat(fields).hasSize(1);
        
        CustomerFormDto.CustomerFieldDto field = fields.get(0);
        assertThat(field.getFieldId()).isEqualTo(fieldMaster.getId());
        assertThat(field.getFieldName()).isEqualTo(fieldMaster.getFieldName());
        assertThat(field.getFieldType()).isEqualTo(fieldMaster.getFieldType().name());
        assertThat(field.getValue()).isEqualTo(fieldData.getFieldValue());
        assertThat(field.getIsRequired()).isEqualTo(fieldMaster.getIsMandatory());
    }

    @Test
    @DisplayName("Should map to AdminReviewDto with organized steps")
    void shouldMapToAdminReviewDtoWithOrganizedSteps() {
        // Given
        List<ApplicationFieldData> fieldDataList = Arrays.asList(fieldData);
        String currentUserId = "admin-1";

        // When
        AdminReviewDto result = applicationMapper.toAdminReviewDto(application, fieldDataList, currentUserId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getApplicationId()).isEqualTo(application.getId());
        assertThat(result.getApplicationNumber()).isEqualTo(application.getApplicationNumber());
        assertThat(result.getProductName()).isEqualTo(product.getName());
        assertThat(result.getApplicantId()).isEqualTo(application.getApplicantId());
        assertThat(result.getStatus()).isEqualTo(application.getStatus());
        assertThat(result.getReviewLevel()).isEqualTo(application.getReviewLevel());
        assertThat(result.getPriority()).isEqualTo(application.getPriority());
        assertThat(result.getIsCurrentReviewer()).isFalse(); // currentReviewerId is null
        
        // Check available actions
        assertThat(result.getAvailableActions()).containsExactly("APPROVE", "REJECT", "REQUEST_REVISION");
        
        // Check steps organization
        assertThat(result.getSteps()).isNotNull();
        assertThat(result.getSteps()).containsKey(1); // adminStepNumber = 1
        
        AdminReviewDto.AdminStepDto step1 = result.getSteps().get(1);
        assertThat(step1).isNotNull();
        assertThat(step1.getStepNumber()).isEqualTo(1);
        assertThat(step1.getTotalFields()).isEqualTo(1);
        assertThat(step1.getApprovedFields()).isEqualTo(0);
        assertThat(step1.getRejectedFields()).isEqualTo(0);
        assertThat(step1.getSections()).containsKey("verification");
        
        List<AdminReviewDto.AdminFieldDto> fields = step1.getSections().get("verification");
        assertThat(fields).hasSize(1);
        
        AdminReviewDto.AdminFieldDto field = fields.get(0);
        assertThat(field.getFieldId()).isEqualTo(fieldMaster.getId());
        assertThat(field.getFieldName()).isEqualTo(fieldMaster.getFieldName());
        assertThat(field.getCustomerValue()).isEqualTo(fieldData.getFieldValue());
        assertThat(field.getCurrentValue()).isEqualTo(fieldData.getFieldValue()); // no admin revision
        assertThat(field.getCanRevise()).isEqualTo(fieldMaster.getAdminCanRevise());
        assertThat(field.getIsSensitiveData()).isEqualTo(fieldMaster.getIsSensitiveData());
        assertThat(field.getShouldMask()).isFalse(); // not confidential/restricted
    }

    @Test
    @DisplayName("Should handle null inputs gracefully")
    void shouldHandleNullInputsGracefully() {
        // Test null product
        assertThat(applicationMapper.toProductDto(null)).isNull();
        
        // Test null master data source
        assertThat(applicationMapper.toMasterDataSourceDto(null)).isNull();
        
        // Test null field master
        assertThat(applicationMapper.toFieldMasterDto(null)).isNull();
        
        // Test null field data
        assertThat(applicationMapper.toApplicationFieldDataDto(null)).isNull();
        
        // Test null application
        assertThat(applicationMapper.toApplicationDto(null, Arrays.asList(fieldData))).isNull();
        assertThat(applicationMapper.toCustomerFormDto(null, Arrays.asList(fieldData))).isNull();
        assertThat(applicationMapper.toAdminReviewDto(null, Arrays.asList(fieldData), "admin-1")).isNull();
    }
}
