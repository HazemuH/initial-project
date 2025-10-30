package com.biomedilab.gateway.auth.controller;

import com.biomedilab.gateway.auth.dto.AuthenticationResult;
import com.biomedilab.gateway.auth.dto.LoginRequest;
import com.biomedilab.gateway.auth.dto.PasswordChangeRequest;
import com.biomedilab.gateway.auth.dto.PasswordResetResult;
import com.biomedilab.gateway.auth.service.AuthenticationService;
import com.biomedilab.gateway.common.exception.BusinessException;
import com.biomedilab.gateway.common.security.RateLimiterService;
import com.biomedilab.gateway.common.util.SecurityUtils;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Authentication Controller (Unified Endpoints, Role-Aware Policies)
 * Provides enterprise-grade authentication behind a single endpoint surface
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final ResponseService responseService;
    private final RateLimiterService rateLimiterService;

    // Smart login endpoint that routes to appropriate authentication
    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    @Operation(summary = "Smart login endpoint", 
        description = "Automatically routes to appropriate authentication method based on username pattern")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authentication successful"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many requests")
    })
    public ResponseEntity<ApiResponse<AuthenticationResult>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = SecurityUtils.getClientIpAddress(httpRequest);
        
        // Rate limiting check
        if (!rateLimiterService.isAuthAllowed(clientIp)) {
            log.warn("Rate limit exceeded for login from IP: {}", clientIp);
            throw new BusinessException("RATE_LIMITED", "Too many login attempts. Please try again later.", HttpStatus.TOO_MANY_REQUESTS);
        }

        // Unified authentication (service handles user type routing)
        var result = authenticationService.authenticateUser(
            request.getUsername(),
            request.getPassword(),
            clientIp
        );
        return responseService.toResponse(responseService.success(result, "OK"));
    }

    @PostMapping("/refresh")
    @PreAuthorize("permitAll()")
    @Audit(menu = "AUTH", action = "TOKEN_REFRESH")
    public ResponseEntity<ApiResponse<AuthenticationResult>> refreshToken(@RequestBody Map<String, String> body) {
        String refreshToken = body != null ? body.get("refreshToken") : null;
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "refreshToken is required", HttpStatus.BAD_REQUEST);
        }
        var result = authenticationService.refreshAccessToken(refreshToken);
        return responseService.toResponse(responseService.success(result, "Token refreshed"));
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    @Audit(menu = "AUTH", action = "LOGOUT")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        String token = null;
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7);
        }
        authenticationService.logout(token, SecurityUtils.getCurrentUsername());
        return responseService.toResponse(responseService.success(null, "Logged out"));
    }

    // Superadmin management endpoints
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @Audit(menu = "AUTH", action = "CHANGE_PASSWORD")
    public ResponseEntity<ApiResponse<Void>> changeSuperadminPassword(@Valid @RequestBody PasswordChangeRequest request, HttpServletRequest httpRequest) {
        final String requestedUsername = request.getUsername();
        final String currentPassword = request.getCurrentPassword();
        final String newPassword = request.getNewPassword();
        final String performedBy = SecurityUtils.getCurrentUsername();

        authenticationService.changeSuperadminPassword(
            requestedUsername, currentPassword, newPassword, performedBy);

        return responseService.toResponse(responseService.success(null, "Password changed"));
    }

    // Admin endpoints
    @PostMapping("/users/{username}/reset-password")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    @Audit(menu = "AUTH", action = "RESET_PASSWORD")
    public ResponseEntity<ApiResponse<PasswordResetResult>> resetUserPassword(@PathVariable String username) {
        final String requestedBy = SecurityUtils.getCurrentUsername();
        PasswordResetResult result = authenticationService.resetUserPassword(username, requestedBy);
        return responseService.toResponse(responseService.success(result, "Password reset initiated"));
    }

    // Health
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Object>> healthCheck() {
        var policy = authenticationService.getSecurityPolicy(false);
        return ResponseEntity.ok(responseService.success(
            Map.of(
                "status", "UP",
                "timestamp", Instant.now(),
                "securityPolicy", policy != null ? "ACTIVE" : "NOT_FOUND"
            ),
            "Authentication service is healthy"
        ));
    }

} 