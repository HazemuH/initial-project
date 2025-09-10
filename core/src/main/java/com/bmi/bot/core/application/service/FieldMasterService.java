package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for FieldMaster management
 */
public interface FieldMasterService {
    
    /**
     * Get fields for customer interface by product and step
     */
    List<FieldMaster> getCustomerFieldsByProductAndStep(String productId, Integer stepNumber);
    
    /**
     * Get all customer steps for a product
     */
    List<Integer> getCustomerStepsByProduct(String productId);
    
    /**
     * Get fields for admin interface by product and step
     */
    List<FieldMaster> getAdminFieldsByProductAndStep(String productId, Integer stepNumber);
    
    /**
     * Get all admin steps for a product
     */
    List<Integer> getAdminStepsByProduct(String productId);
    
    /**
     * Get all fields for a product
     */
    List<FieldMaster> getFieldsByProduct(String productId);
    
    /**
     * Get field master by ID
     */
    Optional<FieldMaster> getFieldMasterById(String id);
    
    /**
     * Get fields with pagination
     */
    Page<FieldMaster> getFieldMasters(Pageable pageable);
    
    /**
     * Get fields with criteria-based filtering and pagination
     */
    Page<FieldMaster> getFieldMasters(Criteria criteria, Pageable pageable);
    
    /**
     * Create new field master
     */
    FieldMaster createFieldMaster(FieldMaster fieldMaster);
    
    /**
     * Update existing field master
     */
    FieldMaster updateFieldMaster(String id, FieldMaster fieldMaster);
    
    /**
     * Delete field master
     */
    void deleteFieldMaster(String id);
    
    /**
     * Get sensitive fields for a product
     */
    List<FieldMaster> getSensitiveFieldsByProduct(String productId);
    
    /**
     * Count fields in customer step
     */
    Long countCustomerFieldsByStep(String productId, Integer stepNumber);
    
    /**
     * Count fields in admin step
     */
    Long countAdminFieldsByStep(String productId, Integer stepNumber);
}
