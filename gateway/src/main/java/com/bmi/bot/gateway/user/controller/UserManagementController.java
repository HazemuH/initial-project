package com.bmi.bot.gateway.user.controller;

import com.bmi.bot.gateway.auth.dto.UserProfileResponse;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.service.LdapService;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.DataMaskingService;
import com.bmi.bot.gateway.common.util.SecurityUtils;
import com.bmi.bot.gateway.user.dto.CreateUserRequest;
import com.bmi.bot.gateway.user.dto.LdapUserPreviewResponse;
import com.bmi.bot.gateway.user.dto.UpdateUserRequest;
import com.bmi.bot.gateway.user.dto.UserSessionResponse;
import com.bmi.bot.gateway.user.service.UserManagementService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * User Management Controller
 * Handles user CRUD operations and session management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User management operations")
public class UserManagementController {

    private final UserManagementService userManagementService;
    private final ResponseService responseService;
    private final SecurityMetrics securityMetrics;
    private final DataMaskingService dataMaskingService;
    private final LdapService ldapService;

    @PostMapping
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Create new user")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating new user: {}", dataMaskingService.maskEmail(request.getEmail()));
        User createdUser = userManagementService.create(request);
        return responseService.toResponse(ApiResponse.success(createdUser, "User created successfully"), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get all users with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @Parameter(description = "Filter criteria") @CriteriaParam Criteria criteria,
            @Parameter(description = "Pageable parameters") Pageable pageable) {
        Page<User> users = userManagementService.findAll(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable("id") User user) {

        return responseService.toResponse(ApiResponse.success(user, "User retrieved successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Update existing user")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable("id") User user, @Valid @RequestBody UpdateUserRequest request) {
        log.info("Updating user: {}", user.getId());
        User updatedUser = userManagementService.update(user, request);
        return responseService.toResponse(ApiResponse.success(updatedUser, "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'DELETE')")
    @Operation(summary = "Delete user")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable("id") User user) {
        log.info("Deleting user: {}", user.getId());
        userManagementService.delete(user);
        return responseService.toResponse(ApiResponse.success(null, "User deleted successfully"), HttpStatus.NO_CONTENT);
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Activate user account")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable("id") User user) {
        userManagementService.activate(user);
        return responseService.toResponse(ApiResponse.success(null, "Activated"));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Deactivate user account")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable("id") User user) {
        userManagementService.deactivate(user);
        return responseService.toResponse(ApiResponse.success(null, "Deactivated"));
    }

    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Unlock user account")
    public ResponseEntity<ApiResponse<Void>> unlockUser(@PathVariable("id") User user) {
        userManagementService.unlock(user);
        return responseService.toResponse(ApiResponse.success(null, "Unlocked"));
    }

    @GetMapping("/{id}/sessions")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get user sessions")
    public ResponseEntity<ApiResponse<List<UserSessionResponse>>> getUserSessions(@PathVariable("id") User user) {
        List<UserSessionResponse> sessions = userManagementService.getUserSessions(user);
        return responseService.toResponse(ApiResponse.success(sessions, "OK"));
    }

    @PostMapping("/{id}/sessions/{sessionId}/invalidate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Invalidate specific user session")
    public ResponseEntity<ApiResponse<Void>> invalidateUserSession(
            @PathVariable("id") User user,
            @PathVariable String sessionId) {
        userManagementService.invalidateUserSession(sessionId);
        return responseService.toResponse(ApiResponse.success(null, "Invalidated"));
    }

    @PostMapping("/{id}/sessions/invalidate-all")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Invalidate all user sessions")
    public ResponseEntity<ApiResponse<Void>> invalidateAllUserSessions(@PathVariable("id") User user) {
        userManagementService.invalidateAllUserSessions(user);
        return responseService.toResponse(ApiResponse.success(null, "Invalidated all"));
    }

    @PostMapping("/sessions/cleanup")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Clean up expired sessions")
    public ResponseEntity<ApiResponse<Void>> cleanupExpiredSessions() {
        userManagementService.cleanupExpiredSessions();
        return responseService.toResponse(ApiResponse.success(null, "Cleanup done"));
    }

    @GetMapping("/ldap/preview")
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Preview LDAP user", description = "Lookup user in LDAP and return data for confirmation")
    public ResponseEntity<ApiResponse<LdapUserPreviewResponse>> previewLdapUser(@RequestParam("username") String username) {
        var opt = ldapService.searchUserByUsername(username);
        if (opt.isEmpty()) {
            return responseService.toResponse(responseService.success(null, "LDAP user not found"));
        }
        var u = opt.get();
        var resp = LdapUserPreviewResponse.builder()
            .username(u.getUsername())
            .email(u.getEmail())
            .fullName(u.getDisplayName())
            .department(u.getDepartment())
            .employeeId(u.getEmployeeId())
            .ldapDn(u.getDistinguishedName())
            .active(u.isActive())
            .build();
        return responseService.toResponse(responseService.success(resp, "LDAP user preview"));
    }

    @PostMapping("/ldap/create")
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Create user from LDAP preview", description = "Create a new regular user using confirmed LDAP data")
    public ResponseEntity<ApiResponse<User>> createUserFromLdap(@Valid @RequestBody CreateUserRequest request) {
        User created = userManagementService.create(request);
        return responseService.toResponse(responseService.success(created, "User created from LDAP data"), HttpStatus.CREATED);
    }

    @GetMapping("/me")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get current authenticated user profile") 
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile() {
        String username = SecurityUtils.getCurrentUsername();

        
        UserProfileResponse profile = userManagementService.getCurrentUserProfile(username);
        return responseService.toResponse(ApiResponse.success(profile, "User profile retrieved successfully"));
    }
    
    @GetMapping("/test")
    @Operation(summary = "Test endpoint for debugging")
    public ResponseEntity<ApiResponse<String>> testAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return responseService.toResponse(responseService.success(
            "Auth: " + (auth != null ? auth.getName() + " - " + auth.getAuthorities() : "null"), 
            "Test successful"));
    }
} 