package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.SecurityPolicy;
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

    boolean existsByPolicyName(String policyName);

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

} 