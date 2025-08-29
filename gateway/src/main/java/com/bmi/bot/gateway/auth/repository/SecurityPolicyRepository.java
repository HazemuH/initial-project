package com.bmi.bot.gateway.auth.repository;

import com.bmi.bot.gateway.auth.entity.SecurityPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Security Policy Entity
 * Provides data access methods for security policies
 */
@Repository
public interface SecurityPolicyRepository extends 
    JpaRepository<SecurityPolicy, String>, 
    JpaSpecificationExecutor<SecurityPolicy> {

    /**
     * Find security policy by name
     * 
     * @param policyName policy name to search for
     * @return Optional containing security policy if found
     */
    Optional<SecurityPolicy> findByPolicyName(String policyName);

    /**
     * Find all active security policies
     * 
     * @return List of active security policies
     */
    List<SecurityPolicy> findByActiveTrue();

    /**
     * Find all inactive security policies
     * 
     * @return List of inactive security policies
     */
    List<SecurityPolicy> findByActiveFalse();

    /**
     * Find security policy by name and active status
     * 
     * @param policyName policy name to search for
     * @param isActive whether the policy is active
     * @return Optional containing security policy if found
     */
    Optional<SecurityPolicy> findByPolicyNameAndActive(String policyName, Boolean isActive);

    /**
     * Check if policy name exists
     * 
     * @param policyName policy name to check
     * @return true if policy name exists
     */
    boolean existsByPolicyName(String policyName);

    /**
     * Count active security policies
     * 
     * @return number of active security policies
     */
    long countByActiveTrue();

    /**
     * Count inactive security policies
     * 
     * @return number of inactive security policies
     */
    long countByActiveFalse();

    /**
     * Find the current default, active security policy.
     * Uses field names directly to avoid JPQL attribute mismatches.
     * 
     * @return Optional containing default active security policy if found
     */
    Optional<SecurityPolicy> findFirstByDefaultPolicyTrueAndActiveTrue();

    /**
     * Find default security policy (alias to keep backward compatibility)
     * 
     * @return Optional containing default security policy if found
     */
    default Optional<SecurityPolicy> findDefaultActivePolicy() {
        return findFirstByDefaultPolicyTrueAndActiveTrue();
    }

    /**
     * Find default security policy (alias for findDefaultActivePolicy)
     * 
     * @return Optional containing default security policy if found
     */
    default Optional<SecurityPolicy> findDefaultPolicy() {
        return findDefaultActivePolicy();
    }

    /**
     * Find security policies by description containing text
     * 
     * @param description text to search for in description
     * @return List of security policies with matching description
     */
    List<SecurityPolicy> findByPolicyDescriptionContainingIgnoreCase(String description);

    /**
     * Find security policies by failed attempts threshold
     * 
     * @param maxFailedAttempts maximum failed attempts threshold
     * @return List of security policies with failed attempts above threshold
     */
    List<SecurityPolicy> findByMaxFailedAttemptsGreaterThanEqual(Integer maxFailedAttempts);

    /**
     * Find security policies by session timeout range
     * 
     * @param minTimeout minimum session timeout in minutes
     * @param maxTimeout maximum session timeout in minutes
     * @return List of security policies within the timeout range
     */
    List<SecurityPolicy> findBySessionTimeoutMinutesBetween(Integer minTimeout, Integer maxTimeout);

    /**
     * Find security policies with forgot password enabled
     * 
     * @return List of security policies with forgot password enabled
     */
    List<SecurityPolicy> findByEnableForgotPasswordTrue();

    /**
     * Find security policies with user password change enabled
     * 
     * @return List of security policies with user password change enabled
     */
    List<SecurityPolicy> findByEnableUserPasswordChangeTrue();

    /**
     * Find security policies with admin password reset enabled
     * 
     * @return List of security policies with admin password reset enabled
     */
    List<SecurityPolicy> findByEnableAdminPasswordResetTrue();
} 