package com.biomedilab.gateway.auth.repository;

import com.biomedilab.gateway.auth.entity.UserSession;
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
 * Repository interface for UserSession entity
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, String>, JpaSpecificationExecutor<UserSession> {
    
    /**
     * Find active session by session token
     */
    Optional<UserSession> findBySessionTokenAndIsActiveTrue(String sessionToken);
    
    /**
     * Find active session by refresh token
     */
    Optional<UserSession> findByRefreshTokenAndIsActiveTrue(String refreshToken);
    
    /**
     * Find all active sessions for a user
     */
    List<UserSession> findByUser_IdAndIsActiveTrue(String userId);
    
    /**
     * Find expired sessions (access token)
     */
    @Query("SELECT us FROM UserSession us WHERE us.expiresAt < :now AND us.isActive = true")
    List<UserSession> findExpiredSessions(@Param("now") LocalDateTime now);
    
    /**
     * Find expired refresh tokens
     */
    @Query("SELECT us FROM UserSession us WHERE us.refreshExpiresAt < :now AND us.isActive = true")
    List<UserSession> findExpiredRefreshTokens(@Param("now") LocalDateTime now);
    
    /**
     * Invalidate all sessions for a user
     */
    @Modifying
    @Query("UPDATE UserSession us SET us.isActive = false WHERE us.user.id = :userId AND us.isActive = true")
    void invalidateAllSessionsForUser(@Param("userId") String userId);
    
    /**
     * Invalidate specific session
     */
    @Modifying
    @Query("UPDATE UserSession us SET us.isActive = false WHERE us.id = :sessionId")
    void invalidateSession(@Param("sessionId") String sessionId);
    
    /**
     * Clean up expired sessions
     */
    @Modifying
    @Query("UPDATE UserSession us SET us.isActive = false WHERE us.expiresAt < :now AND us.isActive = true")
    void cleanupExpiredSessions(@Param("now") LocalDateTime now);
    
    /**
     * Find sessions by IP address
     */
    List<UserSession> findByIpAddressAndIsActiveTrue(String ipAddress);
    
    /**
     * Find sessions by user agent
     */
    @Query("SELECT us FROM UserSession us WHERE us.userAgent LIKE %:userAgent% AND us.isActive = true")
    List<UserSession> findByUserAgentContaining(@Param("userAgent") String userAgent);
} 