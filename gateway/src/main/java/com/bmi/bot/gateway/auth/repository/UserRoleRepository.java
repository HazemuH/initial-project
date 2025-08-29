package com.bmi.bot.gateway.auth.repository;

import com.bmi.bot.gateway.auth.entity.UserRole;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for UserRole entity operations
 */
@Repository
public interface UserRoleRepository extends 
    JpaRepository<UserRole, String>, 
    JpaSpecificationExecutor<UserRole> {
    
    /**
     * Find user roles by user
     * @param user the user entity
     * @return list of user roles
     */
    List<UserRole> findByUser(User user);
    
    /**
     * Find active user roles by user
     * @param user the user entity
     * @return list of active user roles
     */
    List<UserRole> findByUserAndActiveTrue(User user);
    
    /**
     * Find user roles by user and role
     * @param user the user entity
     * @param role the role entity
     * @return list of user roles
     */
    List<UserRole> findByUserAndRole(User user, Role role);
    
    /**
     * Find active user role by user and role
     * @param user the user entity
     * @param role the role entity
     * @return optional user role
     */
    Optional<UserRole> findByUserAndRoleAndActiveTrue(User user, Role role);
    
    /**
     * Count user roles by user
     * @param user the user entity
     * @return count of user roles
     */
    long countByUser(User user);
    
    /**
     * Count active user roles by user
     * @param user the user entity
     * @return count of active user roles
     */
    long countByUserAndActiveTrue(User user);
    
    /**
     * Find users by role ID
     * @param roleId the role ID
     * @return list of users with the role
     */
    
    /**
     * Deprecated: fetching users by role is handled by UserRepository derived methods.
     */
    
    /**
     * Deactivate user roles by user
     * @param userId the user ID
     * @return number of updated records
     */
    @Query("UPDATE UserRole ur SET ur.active = false WHERE ur.user.id = :userId")
    int deactivateByUserId(@Param("userId") String userId);
    
    /**
     * Deactivate user roles by role
     * @param roleId the role ID
     * @return number of updated records
     */
    @Query("UPDATE UserRole ur SET ur.active = false WHERE ur.role.id = :roleId")
    int deactivateByRoleId(@Param("roleId") String roleId);
} 