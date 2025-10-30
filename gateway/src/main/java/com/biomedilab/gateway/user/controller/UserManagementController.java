package com.biomedilab.gateway.user.controller;

import com.biomedilab.gateway.user.dto.UserListItemResponse;
import com.biomedilab.gateway.auth.dto.UserProfileResponse;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.service.LdapService;
import com.biomedilab.gateway.common.security.DataMaskingService;
import com.biomedilab.gateway.common.util.SecurityUtils;
import com.biomedilab.gateway.user.dto.CreateUserRequest;
import com.biomedilab.gateway.user.dto.LdapUserPreviewResponse;
import com.biomedilab.gateway.user.dto.UpdateUserRequest;
import com.biomedilab.gateway.user.dto.UserDetailResponse;
import com.biomedilab.gateway.user.dto.UserSessionResponse;
import com.biomedilab.gateway.user.service.UserManagementService;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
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
    private final DataMaskingService dataMaskingService;
    private final LdapService ldapService;

    @PostMapping
    @PreAuthorize("hasPermission('USER', 'CREATE')")
    @Operation(summary = "Create new user")
    @Audit(menu = "USER", action = "CREATE")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating new user: {}", dataMaskingService.maskEmail(request.getEmail()));
        User createdUser = userManagementService.create(request);
        return responseService.toResponse(ApiResponse.success(createdUser, "User created successfully"), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get all users with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<UserListItemResponse>>> getAllUsers(
            @Parameter(description = "Filter criteria") @CriteriaParam Criteria criteria,
            @Parameter(description = "Pageable parameters") Pageable pageable) {
        Page<UserListItemResponse> users = userManagementService.getUserList(criteria, pageable);
        return responseService.toResponse(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'READ')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserById(@PathVariable("id") String id) {
        UserDetailResponse detail = userManagementService.getUserDetailById(id);
        return responseService.toResponse(ApiResponse.success(detail, "User retrieved successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Update existing user")
    @Audit(menu = "USER", action = "UPDATE")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable("id") User user, @Valid @RequestBody UpdateUserRequest request) {
        log.info("Updating user: {}", user.getId());
        User updatedUser = userManagementService.update(user, request);
        return responseService.toResponse(ApiResponse.success(updatedUser, "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('USER', 'DELETE')")
    @Operation(summary = "Delete user")
    @Audit(menu = "USER", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable("id") User user) {
        log.info("Deleting user: {}", user.getId());
        userManagementService.delete(user);
        return responseService.toResponse(ApiResponse.success(null, "User deleted successfully"), HttpStatus.NO_CONTENT);
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Activate user account")
    @Audit(menu = "USER", action = "ACTIVATE")
    public ResponseEntity<ApiResponse<UserDetailResponse>> activateUser(@PathVariable("id") User user) {
        UserDetailResponse updated = userManagementService.activate(user);
        return responseService.toResponse(ApiResponse.success(updated, "Activated"));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Deactivate user account")
    @Audit(menu = "USER", action = "DEACTIVATE")
    public ResponseEntity<ApiResponse<UserDetailResponse>> deactivateUser(@PathVariable("id") User user) {
        UserDetailResponse updated = userManagementService.deactivate(user);
        return responseService.toResponse(ApiResponse.success(updated, "Deactivated"));
    }

    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Unlock user account")
    @Audit(menu = "USER", action = "UNLOCK")
    public ResponseEntity<ApiResponse<UserDetailResponse>> unlockUser(@PathVariable("id") User user) {
        UserDetailResponse updated = userManagementService.unlock(user);
        return responseService.toResponse(ApiResponse.success(updated, "Unlocked"));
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
    @Audit(menu = "USER", action = "SESSION_INVALIDATE")
    public ResponseEntity<ApiResponse<Void>> invalidateUserSession(
            @PathVariable("id") User user,
            @PathVariable String sessionId) {
        userManagementService.invalidateUserSession(sessionId);
        return responseService.toResponse(ApiResponse.success(null, "Invalidated"));
    }

    @PostMapping("/{id}/sessions/invalidate-all")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Invalidate all user sessions")
    @Audit(menu = "USER", action = "SESSION_INVALIDATE_ALL")
    public ResponseEntity<ApiResponse<Void>> invalidateAllUserSessions(@PathVariable("id") User user) {
        userManagementService.invalidateAllUserSessions(user);
        return responseService.toResponse(ApiResponse.success(null, "Invalidated all"));
    }

    @PostMapping("/sessions/cleanup")
    @PreAuthorize("hasPermission('USER', 'UPDATE')")
    @Operation(summary = "Clean up expired sessions")
    @Audit(menu = "USER", action = "SESSION_CLEANUP")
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
} 
