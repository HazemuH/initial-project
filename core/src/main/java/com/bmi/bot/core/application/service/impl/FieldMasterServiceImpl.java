package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.repository.FieldMasterRepository;
import com.bmi.bot.core.application.service.FieldMasterService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of FieldMasterService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FieldMasterServiceImpl implements FieldMasterService {
    
    private final FieldMasterRepository fieldMasterRepository;
    private final EntitySpecificationBuilder<FieldMaster> fieldMasterSpecificationBuilder;
    
    @Override
    public List<FieldMaster> getCustomerFieldsByProductAndStep(String productId, Integer stepNumber) {
        log.debug("Getting customer fields for product: {} step: {}", productId, stepNumber);
        return fieldMasterRepository.findByProductIdAndCustomerStepNumberAndCustomerVisibleOrderByCustomerDisplayOrder(
            productId, stepNumber, true);
    }
    
    @Override
    public List<Integer> getCustomerStepsByProduct(String productId) {
        log.debug("Getting customer steps for product: {}", productId);
        return fieldMasterRepository.findDistinctCustomerStepNumbersByProductIdAndCustomerVisible(productId, true);
    }
    
    @Override
    public List<FieldMaster> getAdminFieldsByProductAndStep(String productId, Integer stepNumber) {
        log.debug("Getting admin fields for product: {} step: {}", productId, stepNumber);
        return fieldMasterRepository.findByProductIdAndAdminStepNumberAndAdminVisibleOrderByAdminDisplayOrder(
            productId, stepNumber, true);
    }
    
    @Override
    public List<Integer> getAdminStepsByProduct(String productId) {
        log.debug("Getting admin steps for product: {}", productId);
        return fieldMasterRepository.findDistinctAdminStepNumbersByProductIdAndAdminVisible(productId, true);
    }
    
    @Override
    public List<FieldMaster> getFieldsByProduct(String productId) {
        log.debug("Getting all fields for product: {}", productId);
        return fieldMasterRepository.findByProductIdOrderByCustomerStepNumberAscCustomerDisplayOrderAsc(productId);
    }
    
    @Override
    public Optional<FieldMaster> getFieldMasterById(String id) {
        log.debug("Getting field master by ID: {}", id);
        return fieldMasterRepository.findById(id);
    }
    
    @Override
    public Page<FieldMaster> getFieldMasters(Pageable pageable) {
        log.debug("Getting field masters with pagination: {}", pageable);
        return fieldMasterRepository.findAll(pageable);
    }
    
    @Override
    public Page<FieldMaster> getFieldMasters(Criteria criteria, Pageable pageable) {
        log.debug("Getting field masters with criteria: {} and pagination: {}", criteria, pageable);
        return fieldMasterRepository.findAll(criteria.toSpecification(fieldMasterSpecificationBuilder), pageable);
    }
    
    @Override
    @Transactional
    public FieldMaster createFieldMaster(FieldMaster fieldMaster) {
        log.info("Creating new field master: {}", fieldMaster.getFieldName());
        return fieldMasterRepository.save(fieldMaster);
    }
    
    @Override
    @Transactional
    public FieldMaster updateFieldMaster(String id, FieldMaster fieldMaster) {
        log.info("Updating field master: {}", id);
        
        FieldMaster existingField = fieldMasterRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Field master not found: " + id));
        
        // Update fields
        existingField.setFieldName(fieldMaster.getFieldName());
        existingField.setFieldType(fieldMaster.getFieldType());
        existingField.setFieldCategory(fieldMaster.getFieldCategory());
        existingField.setDescription(fieldMaster.getDescription());
        existingField.setIsMandatory(fieldMaster.getIsMandatory());
        existingField.setConditionalMandatory(fieldMaster.getConditionalMandatory());
        existingField.setMasterDataSource(fieldMaster.getMasterDataSource());
        existingField.setMasterDataParams(fieldMaster.getMasterDataParams());
        
        // Customer interface
        existingField.setCustomerStepNumber(fieldMaster.getCustomerStepNumber());
        existingField.setCustomerDisplayOrder(fieldMaster.getCustomerDisplayOrder());
        existingField.setCustomerSection(fieldMaster.getCustomerSection());
        existingField.setCustomerVisible(fieldMaster.getCustomerVisible());
        
        // Admin interface
        existingField.setAdminStepNumber(fieldMaster.getAdminStepNumber());
        existingField.setAdminDisplayOrder(fieldMaster.getAdminDisplayOrder());
        existingField.setAdminSection(fieldMaster.getAdminSection());
        existingField.setAdminVisible(fieldMaster.getAdminVisible());
        
        // BOT configuration
        existingField.setAdminCanRevise(fieldMaster.getAdminCanRevise());
        existingField.setCustomerRevisionRequired(fieldMaster.getCustomerRevisionRequired());
        
        // Security
        existingField.setIsSensitiveData(fieldMaster.getIsSensitiveData());
        existingField.setSensitivityLevel(fieldMaster.getSensitivityLevel());
        
        // Configuration
        existingField.setFieldConfig(fieldMaster.getFieldConfig());
        existingField.setDependencyRules(fieldMaster.getDependencyRules());
        
        return fieldMasterRepository.save(existingField);
    }
    
    @Override
    @Transactional
    public void deleteFieldMaster(String id) {
        log.info("Deleting field master: {}", id);
        
        if (!fieldMasterRepository.existsById(id)) {
            throw new IllegalArgumentException("Field master not found: " + id);
        }
        
        fieldMasterRepository.deleteById(id);
    }
    
    @Override
    public List<FieldMaster> getSensitiveFieldsByProduct(String productId) {
        log.debug("Getting sensitive fields for product: {}", productId);
        return fieldMasterRepository.findByProductIdAndIsSensitiveDataAndCustomerVisible(productId, true, true);
    }
    
    @Override
    public Long countCustomerFieldsByStep(String productId, Integer stepNumber) {
        return fieldMasterRepository.countByProductIdAndCustomerStepNumberAndCustomerVisible(
            productId, stepNumber, true);
    }
    
    @Override
    public Long countAdminFieldsByStep(String productId, Integer stepNumber) {
        return fieldMasterRepository.countByProductIdAndAdminStepNumberAndAdminVisible(
            productId, stepNumber, true);
    }
}
