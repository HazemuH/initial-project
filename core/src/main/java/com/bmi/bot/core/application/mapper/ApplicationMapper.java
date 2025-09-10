package com.bmi.bot.core.application.mapper;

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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Mapper utility for converting entities to DTOs
 * Provides comprehensive mapping for all application entities
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationMapper {
    
    /**
     * Convert Product entity to DTO
     */
    public ProductDto toProductDto(Product product) {
        if (product == null) return null;
        
        ProductDto dto = new ProductDto();
        BeanUtils.copyProperties(product, dto);
        return dto;
    }
    
    /**
     * Convert MasterDataSource entity to DTO
     */
    public MasterDataSourceDto toMasterDataSourceDto(MasterDataSource source) {
        if (source == null) return null;
        
        MasterDataSourceDto dto = new MasterDataSourceDto();
        BeanUtils.copyProperties(source, dto);
        return dto;
    }
    
    /**
     * Convert FieldMaster entity to DTO with related data
     */
    public FieldMasterDto toFieldMasterDto(FieldMaster field) {
        if (field == null) return null;
        
        FieldMasterDto dto = new FieldMasterDto();
        BeanUtils.copyProperties(field, dto);
        
        // Add product information
        if (field.getProduct() != null) {
            dto.setProductId(field.getProduct().getId());
            dto.setProductName(field.getProduct().getName());
            dto.setProductCode(field.getProduct().getCode());
        }
        
        // Add master data source information
        if (field.getMasterDataSource() != null) {
            dto.setMasterDataSourceId(field.getMasterDataSource().getId());
            dto.setMasterDataSourceName(field.getMasterDataSource().getSourceName());
            dto.setMasterDataSource(toMasterDataSourceDto(field.getMasterDataSource()));
        }
        
        return dto;
    }
    
    /**
     * Convert ApplicationFieldData entity to DTO
     */
    public ApplicationFieldDataDto toApplicationFieldDataDto(ApplicationFieldData fieldData) {
        if (fieldData == null) return null;
        
        ApplicationFieldDataDto dto = new ApplicationFieldDataDto();
        BeanUtils.copyProperties(fieldData, dto);
        
        // Add application and field master IDs
        if (fieldData.getApplication() != null) {
            dto.setApplicationId(fieldData.getApplication().getId());
        }
        
        if (fieldData.getFieldMaster() != null) {
            dto.setFieldMasterId(fieldData.getFieldMaster().getId());
            dto.setFieldMaster(toFieldMasterDto(fieldData.getFieldMaster()));
        }
        
        return dto;
    }
    
    /**
     * Convert Application entity to DTO with all related data
     */
    public ApplicationDto toApplicationDto(Application application, List<ApplicationFieldData> fieldDataList) {
        if (application == null) return null;
        
        ApplicationDto dto = new ApplicationDto();
        BeanUtils.copyProperties(application, dto);
        
        // Add product information
        if (application.getProduct() != null) {
            dto.setProductId(application.getProduct().getId());
            dto.setProductName(application.getProduct().getName());
            dto.setProductCode(application.getProduct().getCode());
            dto.setProduct(toProductDto(application.getProduct()));
        }
        
        // Add field data
        if (fieldDataList != null && !fieldDataList.isEmpty()) {
            List<ApplicationFieldDataDto> fieldDtos = fieldDataList.stream()
                .map(this::toApplicationFieldDataDto)
                .collect(Collectors.toList());
            dto.setFieldData(fieldDtos);
        }
        
        return dto;
    }
    
    /**
     * Convert Application and FieldData to Customer Form DTO
     * Organizes data by customer steps and sections
     */
    public CustomerFormDto toCustomerFormDto(Application application, List<ApplicationFieldData> fieldDataList) {
        if (application == null) return null;
        
        CustomerFormDto dto = CustomerFormDto.builder()
            .applicationId(application.getId())
            .applicationNumber(application.getApplicationNumber())
            .productName(application.getProduct().getName())
            .productCode(application.getProduct().getCode())
            .status(application.getStatus().name())
            .canEdit(canCustomerEdit(application))
            .requiresRevision(isCustomerRevisionRequired(fieldDataList))
            .revisionInstructions(getRevisionInstructions(fieldDataList))
            .build();
        
        // Organize fields by customer steps and sections
        Map<Integer, CustomerFormDto.CustomerStepDto> steps = organizeCustomerSteps(fieldDataList);
        dto.setSteps(steps);
        
        return dto;
    }
    
    /**
     * Convert Application and FieldData to Admin Review DTO
     */
    public AdminReviewDto toAdminReviewDto(Application application, List<ApplicationFieldData> fieldDataList, String currentUserId) {
        if (application == null) return null;
        
        AdminReviewDto dto = AdminReviewDto.builder()
            .applicationId(application.getId())
            .applicationNumber(application.getApplicationNumber())
            .productName(application.getProduct().getName())
            .applicantId(application.getApplicantId())
            .status(application.getStatus())
            .reviewLevel(application.getReviewLevel())
            .priority(application.getPriority())
            .submittedAt(application.getSubmittedAt())
            .adminReviewStartedAt(application.getAdminReviewStartedAt())
            .slaDeadline(application.getSlaDeadline())
            .isOverdue(isApplicationOverdue(application))
            .currentReviewerId(application.getCurrentReviewerId())
            .isCurrentReviewer(Objects.equals(currentUserId, application.getCurrentReviewerId()))
            .availableActions(getAvailableActions(application, currentUserId))
            .canEdit(canAdminEdit(application, currentUserId))
            .canApprove(canAdminApprove(application, currentUserId))
            .canReject(canAdminReject(application, currentUserId))
            .build();
        
        // Organize fields by admin steps and sections
        Map<Integer, AdminReviewDto.AdminStepDto> steps = organizeAdminSteps(fieldDataList);
        dto.setSteps(steps);
        
        return dto;
    }
    
    // Helper methods for customer form organization
    private Map<Integer, CustomerFormDto.CustomerStepDto> organizeCustomerSteps(List<ApplicationFieldData> fieldDataList) {
        // Group by customer step number
        Map<Integer, List<ApplicationFieldData>> stepGroups = fieldDataList.stream()
            .filter(fd -> fd.getFieldMaster().getCustomerVisible() && fd.getFieldMaster().getCustomerStepNumber() != null)
            .collect(Collectors.groupingBy(fd -> fd.getFieldMaster().getCustomerStepNumber()));
        
        Map<Integer, CustomerFormDto.CustomerStepDto> steps = new TreeMap<>();
        
        for (Map.Entry<Integer, List<ApplicationFieldData>> entry : stepGroups.entrySet()) {
            Integer stepNumber = entry.getKey();
            List<ApplicationFieldData> stepFields = entry.getValue();
            
            // Group by section within step
            Map<String, List<CustomerFormDto.CustomerFieldDto>> sections = stepFields.stream()
                .collect(Collectors.groupingBy(
                    fd -> fd.getFieldMaster().getCustomerSection() != null ? fd.getFieldMaster().getCustomerSection() : "default",
                    Collectors.mapping(this::toCustomerFieldDto, Collectors.toList())
                ));
            
            // Sort fields within each section by display order
            sections.forEach((section, fields) -> 
                fields.sort(Comparator.comparing(CustomerFormDto.CustomerFieldDto::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)))
            );
            
            CustomerFormDto.CustomerStepDto stepDto = CustomerFormDto.CustomerStepDto.builder()
                .stepNumber(stepNumber)
                .stepTitle("Step " + stepNumber)
                .sections(sections)
                .completed(isStepCompleted(stepFields))
                .hasErrors(stepHasErrors(stepFields))
                .build();
            
            steps.put(stepNumber, stepDto);
        }
        
        return steps;
    }
    
    private CustomerFormDto.CustomerFieldDto toCustomerFieldDto(ApplicationFieldData fieldData) {
        FieldMaster field = fieldData.getFieldMaster();
        
        return CustomerFormDto.CustomerFieldDto.builder()
            .fieldId(field.getId())
            .fieldName(field.getFieldName())
            .fieldType(field.getFieldType().name())
            .label(field.getFieldName()) // Could be enhanced with display names
            .description(field.getDescription())
            .value(fieldData.getFieldValue())
            .isRequired(field.getIsMandatory())
            .isDisabled(fieldData.getIsDisabled())
            .isHidden(fieldData.getIsHidden())
            .validationRules(field.getFieldConfig())
            .validationErrors(parseValidationErrors(fieldData.getValidationErrors()))
            .hasError(!fieldData.getValidationPassed())
            .displayOrder(field.getCustomerDisplayOrder())
            .dependencyRules(field.getDependencyRules())
            .requiresRevision(fieldData.getFieldStatus().name().contains("REVISION"))
            .revisionReason(fieldData.getRevisionInstructions())
            .build();
    }
    
    // Helper methods for admin review organization
    private Map<Integer, AdminReviewDto.AdminStepDto> organizeAdminSteps(List<ApplicationFieldData> fieldDataList) {
        // Similar to customer steps but for admin view
        Map<Integer, List<ApplicationFieldData>> stepGroups = fieldDataList.stream()
            .filter(fd -> fd.getFieldMaster().getAdminVisible() && fd.getFieldMaster().getAdminStepNumber() != null)
            .collect(Collectors.groupingBy(fd -> fd.getFieldMaster().getAdminStepNumber()));
        
        Map<Integer, AdminReviewDto.AdminStepDto> steps = new TreeMap<>();
        
        for (Map.Entry<Integer, List<ApplicationFieldData>> entry : stepGroups.entrySet()) {
            Integer stepNumber = entry.getKey();
            List<ApplicationFieldData> stepFields = entry.getValue();
            
            Map<String, List<AdminReviewDto.AdminFieldDto>> sections = stepFields.stream()
                .collect(Collectors.groupingBy(
                    fd -> fd.getFieldMaster().getAdminSection() != null ? fd.getFieldMaster().getAdminSection() : "default",
                    Collectors.mapping(this::toAdminFieldDto, Collectors.toList())
                ));
            
            sections.forEach((section, fields) -> 
                fields.sort(Comparator.comparing(AdminReviewDto.AdminFieldDto::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)))
            );
            
            AdminReviewDto.AdminStepDto stepDto = AdminReviewDto.AdminStepDto.builder()
                .stepNumber(stepNumber)
                .stepTitle("Step " + stepNumber)
                .sections(sections)
                .hasIssues(stepHasIssues(stepFields))
                .totalFields(stepFields.size())
                .approvedFields((int) stepFields.stream().filter(fd -> "APPROVED".equals(fd.getFieldStatus().name())).count())
                .rejectedFields((int) stepFields.stream().filter(fd -> "REJECTED".equals(fd.getFieldStatus().name())).count())
                .build();
            
            steps.put(stepNumber, stepDto);
        }
        
        return steps;
    }
    
    private AdminReviewDto.AdminFieldDto toAdminFieldDto(ApplicationFieldData fieldData) {
        FieldMaster field = fieldData.getFieldMaster();
        
        return AdminReviewDto.AdminFieldDto.builder()
            .fieldId(field.getId())
            .fieldName(field.getFieldName())
            .fieldType(field.getFieldType().name())
            .label(field.getFieldName())
            .description(field.getDescription())
            .customerValue(shouldMaskField(field) ? com.bmi.common.web.logging.SensitiveDataMasker.mask(fieldData.getFieldValue()) : fieldData.getFieldValue())
            .originalValue(fieldData.getOriginalValue())
            .adminRevisedValue(fieldData.getAdminRevisedValue())
            .currentValue(shouldMaskField(field) ? com.bmi.common.web.logging.SensitiveDataMasker.mask(getCurrentFieldValue(fieldData)) : getCurrentFieldValue(fieldData))
            .canRevise(field.getAdminCanRevise())
            .fieldStatus(fieldData.getFieldStatus().name())
            .approvalLevel(fieldData.getApprovalLevel().name())
            .hasValidationErrors(!fieldData.getValidationPassed())
            .validationErrors(parseValidationErrors(fieldData.getValidationErrors()))
            .lastReviewedBy(fieldData.getLastReviewedBy())
            .lastReviewedAt(fieldData.getLastReviewedAt())
            .rejectionReason(fieldData.getRejectionReason())
            .revisionInstructions(fieldData.getRevisionInstructions())
            .isSensitiveData(field.getIsSensitiveData())
            .sensitivityLevel(field.getSensitivityLevel().name())
            .shouldMask(shouldMaskField(field))
            .displayOrder(field.getAdminDisplayOrder())
            .adminEdited(fieldData.getAdminEdited())
            .adminEditReason(fieldData.getAdminEditReason())
            .build();
    }
    
    // Utility helper methods
    private boolean canCustomerEdit(Application application) {
        return application.getStatus() == Application.ApplicationStatus.DRAFT || 
               application.getStatus() == Application.ApplicationStatus.CUSTOMER_REVISION;
    }
    
    private boolean isCustomerRevisionRequired(List<ApplicationFieldData> fieldDataList) {
        return fieldDataList.stream()
            .anyMatch(fd -> fd.getFieldStatus() == ApplicationFieldData.FieldStatus.REQUIRES_REVISION);
    }
    
    private List<String> getRevisionInstructions(List<ApplicationFieldData> fieldDataList) {
        return fieldDataList.stream()
            .filter(fd -> fd.getRevisionInstructions() != null && !fd.getRevisionInstructions().isEmpty())
            .map(ApplicationFieldData::getRevisionInstructions)
            .collect(Collectors.toList());
    }
    
    private boolean isStepCompleted(List<ApplicationFieldData> stepFields) {
        return stepFields.stream().allMatch(fd -> 
            fd.getValidationPassed() && fd.getFieldValue() != null && !fd.getFieldValue().isEmpty()
        );
    }
    
    private boolean stepHasErrors(List<ApplicationFieldData> stepFields) {
        return stepFields.stream().anyMatch(fd -> !fd.getValidationPassed());
    }
    
    private boolean stepHasIssues(List<ApplicationFieldData> stepFields) {
        return stepFields.stream().anyMatch(fd -> 
            fd.getFieldStatus() == ApplicationFieldData.FieldStatus.REJECTED ||
            fd.getFieldStatus() == ApplicationFieldData.FieldStatus.REQUIRES_REVISION ||
            !fd.getValidationPassed()
        );
    }
    
    private List<String> parseValidationErrors(Object validationErrors) {
        if (validationErrors == null) {
            return List.of();
        }
        if (validationErrors instanceof java.util.Collection<?> col) {
            return col.stream().map(String::valueOf).collect(Collectors.toList());
        }
        if (validationErrors.getClass().isArray()) {
            Object[] arr = (Object[]) validationErrors;
            return java.util.Arrays.stream(arr).map(String::valueOf).collect(Collectors.toList());
        }
        // Fallback: single string or object toString
        return List.of(String.valueOf(validationErrors));
    }
    
    private String getCurrentFieldValue(ApplicationFieldData fieldData) {
        if (fieldData.getAdminRevisedValue() != null) {
            return fieldData.getAdminRevisedValue();
        }
        return fieldData.getFieldValue();
    }
    
    private boolean shouldMaskField(FieldMaster field) {
        return field.getIsSensitiveData() && 
               (field.getSensitivityLevel() == FieldMaster.SensitivityLevel.CONFIDENTIAL ||
                field.getSensitivityLevel() == FieldMaster.SensitivityLevel.RESTRICTED);
    }
    
    private boolean isApplicationOverdue(Application application) {
        return application.getSlaDeadline() != null && 
               application.getSlaDeadline().isBefore(java.time.LocalDateTime.now());
    }
    
    private List<String> getAvailableActions(Application application, String currentUserId) {
        // TODO: Implement based on application status and user permissions
        return List.of("APPROVE", "REJECT", "REQUEST_REVISION");
    }
    
    private boolean canAdminEdit(Application application, String currentUserId) {
        return Objects.equals(currentUserId, application.getCurrentReviewerId()) &&
               (application.getStatus() == Application.ApplicationStatus.ADMIN_REVIEW ||
                application.getStatus() == Application.ApplicationStatus.SUPERVISOR_REVIEW);
    }
    
    private boolean canAdminApprove(Application application, String currentUserId) {
        return canAdminEdit(application, currentUserId);
    }
    
    private boolean canAdminReject(Application application, String currentUserId) {
        return canAdminEdit(application, currentUserId);
    }
}
