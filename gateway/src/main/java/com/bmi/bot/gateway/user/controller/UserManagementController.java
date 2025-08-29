package com.bmi.bot.gateway.user.controller;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.DataMaskingService;
import com.bmi.bot.gateway.user.dto.UserSessionResponse;
import com.bmi.bot.gateway.user.service.UserManagementService;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.micrometer.core.instrument.Timer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

import com.bmi.bot.gateway.auth.service.LdapService;
import com.bmi.bot.gateway.user.dto.LdapUserPreviewResponse;
import com.bmi.bot.gateway.user.dto.CreateUserRequest;

/**
 * User Management Controller
 * Handles user CRUD operations and session management
 * Integrated with monitoring and security metrics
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
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody User user, HttpServletRequest request) {
        Timer.Sample timer = securityMetrics.startApiTimer();
        try {
            log.info("Creating new user: {}", dataMaskingService.maskEmail(user.getEmail()));
            securityMetrics.recordApiRequest(request.getMethod(), request.getRequestURI());
            
            User createdUser = userManagementService.createUser(user);
            
            log.info("User created successfully with ID: {}", createdUser.getId());
            return ResponseEntity.ok(ApiResponse.success(createdUser, "User created successfully"));
        } finally {
            securityMetrics.recordApiResponse(timer, request.getMethod(), request.getRequestURI(), 200);
        }
    }

    @GetMapping
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get all users with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @Parameter(description = "Pageable parameters") Pageable pageable,
            @Parameter(description = "Search criteria") @RequestParam(required = false) String search,
            HttpServletRequest request) {
        Timer.Sample timer = securityMetrics.startApiTimer();
        try {
            log.debug("Getting all users with search: {} and pageable: {}", search, pageable);
            securityMetrics.recordApiRequest(request.getMethod(), request.getRequestURI());
            
            Page<User> users = userManagementService.getAllUsers(pageable, search);
            
            return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
        } finally {
            securityMetrics.recordApiResponse(timer, request.getMethod(), request.getRequestURI(), 200);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable("id") User user, HttpServletRequest request) {
        Timer.Sample timer = securityMetrics.startApiTimer();
        try {
            log.debug("Getting user by ID: {}", user.getId());
            securityMetrics.recordApiRequest(request.getMethod(), request.getRequestURI());
            
            return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
        } finally {
            securityMetrics.recordApiResponse(timer, request.getMethod(), request.getRequestURI(), 200);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Update existing user")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable("id") User user, @RequestBody User updateData, HttpServletRequest request) {
        Timer.Sample timer = securityMetrics.startApiTimer();
        try {
            log.info("Updating user: {} with email: {}", user.getId(), dataMaskingService.maskEmail(updateData.getEmail()));
            securityMetrics.recordApiRequest(request.getMethod(), request.getRequestURI());
            
            User updatedUser = userManagementService.updateUser(user, updateData);
            
            log.info("User updated successfully with ID: {}", updatedUser.getId());
            return ResponseEntity.ok(ApiResponse.success(updatedUser, "User updated successfully"));
        } finally {
            securityMetrics.recordApiResponse(timer, request.getMethod(), request.getRequestURI(), 200);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'DELETE')")
    @Operation(summary = "Delete user")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable("id") User user, HttpServletRequest request) {
        Timer.Sample timer = securityMetrics.startApiTimer();
        try {
            log.info("Deleting user: {}", user.getId());
            securityMetrics.recordApiRequest(request.getMethod(), request.getRequestURI());
            
            userManagementService.deleteUser(user);
            
            log.info("User deleted successfully with ID: {}", user.getId());
            return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
        } finally {
            securityMetrics.recordApiResponse(timer, request.getMethod(), request.getRequestURI(), 200);
        }
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Activate user account")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable("id") User user) {
        userManagementService.activateUser(user);
        return ResponseEntity.ok(ApiResponse.success(null, "Activated"));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Deactivate user account")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable("id") User user) {
        userManagementService.deactivateUser(user);
        return ResponseEntity.ok(ApiResponse.success(null, "Deactivated"));
    }

    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Unlock user account")
    public ResponseEntity<ApiResponse<Void>> unlockUser(@PathVariable("id") User user) {
        userManagementService.unlockUser(user);
        return ResponseEntity.ok(ApiResponse.success(null, "Unlocked"));
    }

    @GetMapping("/{id}/sessions")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get user sessions")
    public ResponseEntity<ApiResponse<List<UserSessionResponse>>> getUserSessions(@PathVariable("id") User user) {
        List<UserSessionResponse> sessions = userManagementService.getUserSessions(user);
        return ResponseEntity.ok(ApiResponse.success(sessions, "OK"));
    }

    @PostMapping("/{id}/sessions/{sessionId}/invalidate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Invalidate specific user session")
    public ResponseEntity<ApiResponse<Void>> invalidateUserSession(
            @PathVariable("id") User user,
            @PathVariable String sessionId) {
        userManagementService.invalidateUserSession(sessionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Invalidated"));
    }

    @PostMapping("/{id}/sessions/invalidate-all")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Invalidate all user sessions")
    public ResponseEntity<ApiResponse<Void>> invalidateAllUserSessions(@PathVariable("id") User user) {
        userManagementService.invalidateAllUserSessions(user);
        return ResponseEntity.ok(ApiResponse.success(null, "Invalidated all"));
    }

    @PostMapping("/sessions/cleanup")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Clean up expired sessions")
    public ResponseEntity<ApiResponse<Void>> cleanupExpiredSessions() {
        userManagementService.cleanupExpiredSessions();
        return ResponseEntity.ok(ApiResponse.success(null, "Cleanup done"));
    }

    @GetMapping("/ldap/preview")
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Preview LDAP user", description = "Lookup user in LDAP and return data for confirmation")
    public ResponseEntity<ApiResponse<LdapUserPreviewResponse>> previewLdapUser(@RequestParam("username") String username) {
        var opt = ldapService.searchUserByUsername(username);
        if (opt.isEmpty()) {
            return ResponseEntity.ok(responseService.success(null, "LDAP user not found"));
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
        return ResponseEntity.ok(responseService.success(resp, "LDAP user preview"));
    }

    @PostMapping("/ldap/create")
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Create user from LDAP preview", description = "Create a new regular user using confirmed LDAP data")
    public ResponseEntity<ApiResponse<User>> createUserFromLdap(@RequestBody CreateUserRequest request) {
        // Simple pass-through to existing create; service should set LDAP flags if needed
        User created = userManagementService.create(request);
        return ResponseEntity.ok(responseService.success(created, "User created from LDAP data"));
    }
} 