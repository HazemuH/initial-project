package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.rbac.dto.RoleUserSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {
    
    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by LDAP DN
     */
    Optional<User> findByLdapDn(String ldapDn);
    
    /**
     * Find user by employee ID
     */
    Optional<User> findByEmployeeId(String employeeId);
    
    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Find active users by department
     */
    @Query("SELECT u FROM User u WHERE u.department = :department AND u.isActive = true")
    List<User> findActiveUsersByDepartment(@Param("department") String department);
    
    /**
     * Find users by active status
     */
    List<User> findByIsActive(Boolean isActive);
    
    /**
     * Find locked users
     */
    @Query("SELECT u FROM User u WHERE u.isLocked = true OR u.isActive = false")
    List<User> findLockedUsers();

    /**
     * Find user by username and active status
     */
    Optional<User> findByUsernameAndIsActiveTrue(String username);

    /**
     * Find user by ID and active status
     */
    Optional<User> findByIdAndIsActiveTrue(String id);

    /**
     * Fetch user with roles and role permissions eagerly for detail view
     */
    @Query("SELECT u FROM User u " +
           "LEFT JOIN FETCH u.userRoles ur " +
           "LEFT JOIN FETCH ur.role r " +
           "LEFT JOIN FETCH r.rolePermissions rp " +
           "LEFT JOIN FETCH rp.permission p " +
           "WHERE u.id = :id")
    Optional<User> findByIdWithRolesAndPermissions(@Param("id") String id);

    /**
     * Find users by user type
     */
    List<User> findByUserType(String userType);

    /**
     * Find distinct active users by role id/code (JPA-derived)
     */
    List<User> findDistinctByUserRoles_Role_IdAndUserRoles_ActiveTrueAndIsActiveTrue(String roleId);
    List<User> findDistinctByUserRoles_Role_RoleNameAndUserRoles_ActiveTrueAndIsActiveTrue(String roleName);

    /**
     * Update failed login attempts for a user
     * 
     * @param username username of the user
     * @param failedAttempts new failed attempts count
     * @param lastFailedAttemptAt timestamp of last failed attempt
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE User u SET u.failedAttempts = :failedAttempts, " +
           "u.lastFailedAttempt = :lastFailedAttemptAt, u.failedAttemptsAt = :lastFailedAttemptAt, " +
           "u.updatedAt = CURRENT_TIMESTAMP WHERE u.username = :username")
    int updateFailedLoginAttempts(
        @Param("username") String username,
        @Param("failedAttempts") Integer failedAttempts,
        @Param("lastFailedAttemptAt") LocalDateTime lastFailedAttemptAt);

    /**
     * Lock user account
     * 
     * @param username username of the user
     * @param lockoutTime timestamp when account was locked
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE User u SET u.isLocked = true, u.accountLockedAt = :lockoutTime, " +
           "u.updatedAt = CURRENT_TIMESTAMP WHERE u.username = :username")
    int lockUserAccount(
        @Param("username") String username,
        @Param("lockoutTime") LocalDateTime lockoutTime);

    /**
     * Unlock user account
     * 
     * @param username username of the user
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE User u SET u.isLocked = false, u.accountLockedAt = NULL, " +
           "u.failedAttempts = 0, u.lastFailedAttempt = NULL, u.failedAttemptsAt = NULL, " +
           "u.updatedAt = CURRENT_TIMESTAMP WHERE u.username = :username")
    int unlockUserAccount(@Param("username") String username);

    /**
     * Update last login information
     * 
     * @param username username of the user
     * @param loginTime timestamp of login
     * @param ipAddress IP address of login
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime, u.lastLoginIp = :ipAddress, " +
           "u.lastSuccessfulLogin = :loginTime, u.lastActivity = :loginTime, " +
           "u.failedAttempts = 0, u.lastFailedAttempt = NULL, u.failedAttemptsAt = NULL, " +
           "u.updatedAt = CURRENT_TIMESTAMP WHERE u.username = :username")
    int updateLastLogin(
        @Param("username") String username,
        @Param("loginTime") LocalDateTime loginTime,
        @Param("ipAddress") String ipAddress);

    /**
     * Update last activity
     * 
     * @param username username of the user
     * @param activityTime timestamp of activity
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE User u SET u.lastActivity = :activityTime, " +
           "u.updatedAt = CURRENT_TIMESTAMP WHERE u.username = :username")
    int updateLastActivity(
        @Param("username") String username,
        @Param("activityTime") LocalDateTime activityTime);

    /**
     * Find users with failed attempts above threshold
     * 
     * @param threshold minimum number of failed attempts
     * @return List of users with failed attempts above threshold
     */
    @Query("SELECT u FROM User u WHERE u.failedAttempts >= :threshold")
    List<User> findUsersWithFailedAttemptsAboveThreshold(@Param("threshold") Integer threshold);

    /**
     * Find users with expired lockouts
     * 
     * @param expiresBefore lockout expiry time
     * @return List of users with expired lockouts
     */
    @Query("SELECT u FROM User u WHERE u.isLocked = true AND u.accountLockedAt IS NOT NULL AND u.accountLockedAt < :expiresBefore")
    List<User> findUsersWithExpiredLockouts(@Param("expiresBefore") LocalDateTime expiresBefore);

    /**
     * Users assigned to a role (active assignments only) projected for RoleUserSummary
     */
    @Query("SELECT new com.biomedilab.gateway.rbac.dto.RoleUserSummaryDto(u.id, u.fullName, u.username, u.email, u.phoneNumber, ur.assignedAt, "
        + "CASE WHEN u.isLocked = true THEN 'LOCKED' WHEN u.isActive = false THEN 'INACTIVE' ELSE 'ACTIVE' END) "
        + "FROM UserRole ur JOIN ur.user u WHERE ur.role.id = :roleId AND ur.active = true ORDER BY u.fullName")
    List<RoleUserSummaryDto> findRoleUsers(@Param("roleId") String roleId);

    /**
     * Pageable version
     */
    @Query(value = "SELECT new com.biomedilab.gateway.rbac.dto.RoleUserSummaryDto(u.id, u.fullName, u.username, u.email, u.phoneNumber, ur.assignedAt, "
        + "CASE WHEN u.isLocked = true THEN 'LOCKED' WHEN u.isActive = false THEN 'INACTIVE' ELSE 'ACTIVE' END) "
        + "FROM UserRole ur JOIN ur.user u WHERE ur.role.id = :roleId AND ur.active = true",
        countQuery = "SELECT COUNT(u.id) FROM UserRole ur JOIN ur.user u WHERE ur.role.id = :roleId AND ur.active = true")
    Page<RoleUserSummaryDto> findRoleUsers(@Param("roleId") String roleId, Pageable pageable);
} 