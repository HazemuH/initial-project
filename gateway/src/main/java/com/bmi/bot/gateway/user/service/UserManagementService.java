package com.bmi.bot.gateway.user.service;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.user.dto.CreateUserRequest;
import com.bmi.bot.gateway.user.dto.UpdateUserRequest;
import com.bmi.bot.gateway.user.dto.UserSessionResponse;
import com.bmi.common.base.service.BaseService;
import com.bmi.common.specification.criteria.Criteria;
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
     * Find user by ID
     */
    Optional<User> findById(String id);
    
    /**
     * Activate user account
     */
    void activate(User user);
    
    /**
     * Deactivate user account
     */
    void deactivate(User user);
    
    /**
     * Unlock user account
     */
    void unlock(User user);
    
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

    // ========== ADDITIONAL METHODS FOR CONTROLLER ==========
    
    /**
     * Create new user (alias for create method)
     */
    default User createUser(User user) {
        return create(new CreateUserRequest());
    }
    
    /**
     * Get all users with pagination and search
     */
    Page<User> getAllUsers(Pageable pageable, String search);
    
    /**
     * Update user (alias for update method)
     */
    default User updateUser(User user, User updateData) {
        return update(user, new UpdateUserRequest());
    }
    
    /**
     * Delete user (alias for delete method)
     */
    default void deleteUser(User user) {
        delete(user);
    }
    
    /**
     * Activate user (alias for activate method)
     */
    default void activateUser(User user) {
        activate(user);
    }
    
    /**
     * Deactivate user (alias for deactivate method)
     */
    default void deactivateUser(User user) {
        deactivate(user);
    }
    
    /**
     * Unlock user (alias for unlock method)
     */
    default void unlockUser(User user) {
        unlock(user);
    }
} 