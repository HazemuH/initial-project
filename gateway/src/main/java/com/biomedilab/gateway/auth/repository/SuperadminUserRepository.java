package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.SuperadminUser;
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
 * Repository for Superadmin User Entity
 * Provides data access methods for superadmin users
 * Includes methods for security and account management
 */
@Repository
public interface SuperadminUserRepository extends 
    JpaRepository<SuperadminUser, String>, 
    JpaSpecificationExecutor<SuperadminUser> {

    /**
     * Find superadmin user by username
     * 
     * @param username username to search for
     * @return Optional containing superadmin user if found
     */
    Optional<SuperadminUser> findByUsername(String username);

    /**
     * Find superadmin user by email
     * 
     * @param email email to search for
     * @return Optional containing superadmin user if found
     */
    Optional<SuperadminUser> findByEmail(String email);

    /**
     * Find superadmin user by username and account status
     * 
     * @param username username to search for
     * @param accountStatus account status to filter by
     * @return Optional containing superadmin user if found
     */
    Optional<SuperadminUser> findByUsernameAndAccountStatus(String username, SuperadminUser.AccountStatus accountStatus);

    /**
     * Find all superadmin users by account status
     * 
     * @param accountStatus account status to filter by
     * @return List of superadmin users with the specified status
     */
    List<SuperadminUser> findByAccountStatus(SuperadminUser.AccountStatus accountStatus);

    /**
     * Find all active superadmin users
     * 
     * @return List of active superadmin users
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.accountStatus = 'ACTIVE'")
    List<SuperadminUser> findAllActiveUsers();

    /**
     * Find all system superadmin users (cannot be deactivated)
     * 
     * @return List of system superadmin users
     */
    List<SuperadminUser> findByIsSystemUserTrue();

    /**
     * Find all deletion-protected superadmin users
     * 
     * @return List of deletion-protected superadmin users
     */
    List<SuperadminUser> findByDeletionProtectedTrue();

    /**
     * Find superadmin users with forced password change
     * 
     * @return List of superadmin users with forced password change
     */
    List<SuperadminUser> findByForcePasswordChangeTrue();

    /**
     * Find superadmin users by failed login attempts threshold
     * 
     * @param threshold minimum number of failed attempts
     * @return List of superadmin users with failed attempts above threshold
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.failedLoginAttempts >= :threshold")
    List<SuperadminUser> findUsersWithFailedAttemptsAboveThreshold(@Param("threshold") Integer threshold);

    /**
     * Find superadmin users with locked accounts
     * 
     * @return List of superadmin users with locked accounts
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.accountStatus = 'LOCKED'")
    List<SuperadminUser> findLockedUsers();

    /**
     * Find superadmin users with expired lockouts
     * 
     * @param currentTime current time to check against
     * @param lockoutDuration lockout duration in minutes
     * @return List of superadmin users with expired lockouts
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.accountStatus = 'LOCKED' AND su.accountLockedAt IS NOT NULL AND su.accountLockedAt < :expiresBefore")
    List<SuperadminUser> findUsersWithExpiredLockouts(@Param("expiresBefore") LocalDateTime expiresBefore);

    /**
     * Check if username exists
     * 
     * @param username username to check
     * @return true if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     * 
     * @param email email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Count superadmin users by account status
     * 
     * @param accountStatus account status to count
     * @return number of users with the specified status
     */
    long countByAccountStatus(SuperadminUser.AccountStatus accountStatus);

    /**
     * Count active superadmin users
     * 
     * @return number of active superadmin users
     */
    @Query("SELECT COUNT(su) FROM SuperadminUser su WHERE su.accountStatus = 'ACTIVE'")
    long countActiveUsers();

    /**
     * Count system superadmin users
     * 
     * @return number of system superadmin users
     */
    long countByIsSystemUserTrue();

    /**
     * Count deletion-protected superadmin users
     * 
     * @return number of deletion-protected superadmin users
     */
    long countByDeletionProtectedTrue();

    /**
     * Update failed login attempts for a user
     * 
     * @param username username of the user
     * @param failedAttempts new failed attempts count
     * @param lastFailedAttemptAt timestamp of last failed attempt
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE SuperadminUser su SET su.failedLoginAttempts = :failedAttempts, " +
           "su.lastFailedAttemptAt = :lastFailedAttemptAt, su.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE su.username = :username")
    int updateFailedLoginAttempts(
        @Param("username") String username,
        @Param("failedAttempts") Integer failedAttempts,
        @Param("lastFailedAttemptAt") LocalDateTime lastFailedAttemptAt);

    /**
     * Lock superadmin user account
     * 
     * @param username username of the user
     * @param lockoutTime timestamp when account was locked
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE SuperadminUser su SET su.accountStatus = 'LOCKED', su.accountLockedAt = :lockoutTime, " +
           "su.updatedAt = CURRENT_TIMESTAMP WHERE su.username = :username")
    int lockUserAccount(
        @Param("username") String username,
        @Param("lockoutTime") LocalDateTime lockoutTime);

    /**
     * Unlock superadmin user account
     * 
     * @param username username of the user
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE SuperadminUser su SET su.accountStatus = 'ACTIVE', su.accountLockedAt = NULL, " +
           "su.failedLoginAttempts = 0, su.lastFailedAttemptAt = NULL, su.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE su.username = :username")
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
    @Query("UPDATE SuperadminUser su SET su.lastLoginAt = :loginTime, su.lastLoginIp = :ipAddress, " +
           "su.failedLoginAttempts = 0, su.lastFailedAttemptAt = NULL, su.accountLockedAt = NULL, " +
           "su.updatedAt = CURRENT_TIMESTAMP WHERE su.username = :username")
    int updateLastLogin(
        @Param("username") String username,
        @Param("loginTime") LocalDateTime loginTime,
        @Param("ipAddress") String ipAddress);

    /**
     * Update password for superadmin user
     * 
     * @param username username of the user
     * @param passwordHash new password hash
     * @param passwordChangedAt timestamp when password was changed
     * @param forcePasswordChange whether to force password change
     * @return number of rows updated
     */
    @Modifying
    @Query("UPDATE SuperadminUser su SET su.passwordHash = :passwordHash, " +
           "su.passwordChangedAt = :passwordChangedAt, su.forcePasswordChange = :forcePasswordChange, " +
           "su.updatedAt = CURRENT_TIMESTAMP WHERE su.username = :username")
    int updatePassword(
        @Param("username") String username,
        @Param("passwordHash") String passwordHash,
        @Param("passwordChangedAt") LocalDateTime passwordChangedAt,
        @Param("forcePasswordChange") Boolean forcePasswordChange);

    /**
     * Find superadmin users by creation date range
     * 
     * @param startDate start date for range
     * @param endDate end date for range
     * @return List of superadmin users created in the date range
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.createdAt BETWEEN :startDate AND :endDate")
    List<SuperadminUser> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    /**
     * Find superadmin users by last login date range
     * 
     * @param startDate start date for range
     * @param endDate end date for range
     * @return List of superadmin users with last login in the date range
     */
    @Query("SELECT su FROM SuperadminUser su WHERE su.lastLoginAt BETWEEN :startDate AND :endDate")
    List<SuperadminUser> findByLastLoginAtBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
} 
