package com.biomedilab.gateway.user.service;

import com.biomedilab.gateway.user.dto.UserListItemResponse;
import com.biomedilab.gateway.auth.dto.UserProfileResponse;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.user.dto.CreateUserRequest;
import com.biomedilab.gateway.user.dto.UpdateUserRequest;
import com.biomedilab.gateway.user.dto.UserDetailResponse;
import com.biomedilab.gateway.user.dto.UserSessionResponse;
import com.biomedilab.common.base.service.BaseService;
import com.biomedilab.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserManagementService extends BaseService<User> {
    
    /**
     * Create new user
     */
    User create(CreateUserRequest request);
    
    /**
     * Update existing user
     */
    User update(User user, UpdateUserRequest request);
    
    /**
     * Delete user
     */
    void delete(User user);
    
    /**
     * Find all users with criteria and pagination
     */
    Page<User> findAll(Criteria criteria, Pageable pageable);

    /**
     * Get list items for user list page with roles, lastLogin, status
     */
    Page<UserListItemResponse> getUserList(Criteria criteria, Pageable pageable);
    
    /**
     * Find user by ID
     */
    Optional<User> findById(String id);
    
    /**
     * Get detailed user response by id (with roles and status fields)
     */
    UserDetailResponse getUserDetailById(String id);
    
    /**
     * Activate user account
     */
    UserDetailResponse activate(User user);
    
    /**
     * Deactivate user account
     */
    UserDetailResponse deactivate(User user);
    
    /**
     * Unlock user account
     */
    UserDetailResponse unlock(User user);
    
    /**
     * Get user sessions
     */
    List<UserSessionResponse> getUserSessions(User user);
    
    /**
     * Invalidate specific user session
     */
    void invalidateUserSession(String sessionId);
    
    /**
     * Invalidate all user sessions
     */
    void invalidateAllUserSessions(User user);
    
    /**
     * Clean up expired sessions
     */
    void cleanupExpiredSessions();

    /**
     * Get current authenticated user profile by username (from security context)
     */
    UserProfileResponse getCurrentUserProfile(String username);
} 