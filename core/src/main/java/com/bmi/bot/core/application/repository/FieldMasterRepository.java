package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.FieldMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for FieldMaster entity
 */
@Repository
public interface FieldMasterRepository extends JpaRepository<FieldMaster, String>, JpaSpecificationExecutor<FieldMaster> {
    
    // Customer Interface Queries
    
    /**
     * Get fields for customer interface by product and step
     */
    List<FieldMaster> findByProductIdAndCustomerStepNumberAndCustomerVisibleOrderByCustomerDisplayOrder(
        String productId, Integer stepNumber, Boolean customerVisible);
    
    /**
     * Get distinct customer step numbers for a product
     */
    @Query("SELECT DISTINCT f.customerStepNumber FROM FieldMaster f WHERE f.product.id = :productId AND f.customerVisible = :visible AND f.customerStepNumber IS NOT NULL ORDER BY f.customerStepNumber")
    List<Integer> findDistinctCustomerStepNumbersByProductIdAndCustomerVisible(
        @Param("productId") String productId, @Param("visible") Boolean visible);
    
    /**
     * Count fields in customer step
     */
    Long countByProductIdAndCustomerStepNumberAndCustomerVisible(
        String productId, Integer stepNumber, Boolean visible);
    
    // Admin Interface Queries
    
    /**
     * Get fields for admin interface by product and step
     */
    List<FieldMaster> findByProductIdAndAdminStepNumberAndAdminVisibleOrderByAdminDisplayOrder(
        String productId, Integer stepNumber, Boolean adminVisible);
    
    /**
     * Get distinct admin step numbers for a product
     */
    @Query("SELECT DISTINCT f.adminStepNumber FROM FieldMaster f WHERE f.product.id = :productId AND f.adminVisible = :visible AND f.adminStepNumber IS NOT NULL ORDER BY f.adminStepNumber")
    List<Integer> findDistinctAdminStepNumbersByProductIdAndAdminVisible(
        @Param("productId") String productId, @Param("visible") Boolean visible);
    
    /**
     * Count fields in admin step
     */
    Long countByProductIdAndAdminStepNumberAndAdminVisible(
        String productId, Integer stepNumber, Boolean visible);
    
    // General Queries
    
    /**
     * Get all fields for a product ordered by customer step
     */
    List<FieldMaster> findByProductIdOrderByCustomerStepNumberAscCustomerDisplayOrderAsc(String productId);
    
    /**
     * Find fields by master data source
     */
    List<FieldMaster> findByMasterDataSourceIdAndProduct_IsActive(String masterDataSourceId, Boolean isActive);
    
    /**
     * Find sensitive fields for a product
     */
    List<FieldMaster> findByProductIdAndIsSensitiveDataAndCustomerVisible(
        String productId, Boolean isSensitiveData, Boolean customerVisible);
}
