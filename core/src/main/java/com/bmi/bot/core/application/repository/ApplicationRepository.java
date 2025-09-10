package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Application entity
 */
@Repository
public interface ApplicationRepository extends JpaRepository<Application, String>, JpaSpecificationExecutor<Application> {
    
    /**
     * Find application by application number
     */
    Optional<Application> findByApplicationNumber(String applicationNumber);
    
    /**
     * Find applications by applicant
     */
    List<Application> findByApplicantIdOrderByCreatedAtDesc(String applicantId);
    
    /**
     * Find applications by status and current reviewer
     */
    List<Application> findByStatusAndCurrentReviewerIdOrderByCreatedAtAsc(
        Application.ApplicationStatus status, String reviewerId);
    
    /**
     * Find applications by status and reviewer role
     */
    @Query("SELECT a FROM Application a WHERE a.status IN :statuses AND a.currentReviewerRole = :role ORDER BY a.priority DESC, a.createdAt ASC")
    List<Application> findByStatusInAndCurrentReviewerRoleOrderByPriorityDescCreatedAtAsc(
        @Param("statuses") List<Application.ApplicationStatus> statuses, 
        @Param("role") Application.ReviewerRole role);
    
    /**
     * Count applications by status and reviewer role
     */
    Long countByStatusAndCurrentReviewerRole(Application.ApplicationStatus status, Application.ReviewerRole role);
    
    /**
     * Count overdue applications
     */
    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status AND a.slaDeadline < :currentTime")
    Long countOverdueByStatus(@Param("status") Application.ApplicationStatus status, @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Find applications pending review by product
     */
    @Query("SELECT a FROM Application a WHERE a.product.code = :productCode AND a.status IN :statuses ORDER BY a.createdAt ASC")
    List<Application> findPendingByProductCode(
        @Param("productCode") String productCode, 
        @Param("statuses") List<Application.ApplicationStatus> statuses);
    
    /**
     * Check if application number exists
     */
    boolean existsByApplicationNumber(String applicationNumber);
}
