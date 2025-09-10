package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.ApplicationFieldData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ApplicationFieldData entity
 */
@Repository
public interface ApplicationFieldDataRepository extends JpaRepository<ApplicationFieldData, String>, JpaSpecificationExecutor<ApplicationFieldData> {
    
    /**
     * Find all field data for an application
     */
    List<ApplicationFieldData> findByApplicationIdOrderByFieldMaster_CustomerDisplayOrder(String applicationId);
    
    /**
     * Find specific field data
     */
    Optional<ApplicationFieldData> findByApplicationIdAndFieldMaster_FieldName(String applicationId, String fieldName);
    
    /**
     * Find field data by application and field master
     */
    Optional<ApplicationFieldData> findByApplicationIdAndFieldMasterId(String applicationId, String fieldMasterId);
    
    /**
     * Find fields requiring review
     */
    @Query("SELECT afd FROM ApplicationFieldData afd WHERE afd.application.id = :applicationId AND afd.fieldStatus IN :statuses")
    List<ApplicationFieldData> findByApplicationIdAndFieldStatusIn(
        @Param("applicationId") String applicationId, 
        @Param("statuses") List<ApplicationFieldData.FieldStatus> statuses);
    
    /**
     * Find sensitive field data
     */
    @Query("SELECT afd FROM ApplicationFieldData afd WHERE afd.application.id = :applicationId AND afd.fieldMaster.isSensitiveData = true")
    List<ApplicationFieldData> findSensitiveFieldsByApplicationId(@Param("applicationId") String applicationId);
    
    /**
     * Count fields by status
     */
    Long countByApplicationIdAndFieldStatus(String applicationId, ApplicationFieldData.FieldStatus fieldStatus);
    
    /**
     * Find fields edited by admin
     */
    List<ApplicationFieldData> findByApplicationIdAndAdminEditedTrue(String applicationId);
    
    /**
     * Find fields requiring customer revision
     */
    List<ApplicationFieldData> findByApplicationIdAndFieldStatus(
        String applicationId, ApplicationFieldData.FieldStatus fieldStatus);
}
