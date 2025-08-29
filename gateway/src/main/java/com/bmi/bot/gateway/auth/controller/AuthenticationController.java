package com.bmi.bot.gateway.auth.controller;

import com.bmi.bot.gateway.auth.dto.AuthenticationResult;
import com.bmi.bot.gateway.auth.dto.LoginRequest;
import com.bmi.bot.gateway.auth.dto.PasswordChangeRequest;
import com.bmi.bot.gateway.auth.dto.PasswordResetResult;
import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.common.web.wrapper.ApiResponse;
import com.bmi.common.web.service.ResponseService;
import com.bmi.bot.gateway.common.util.SecurityUtils;
import com.bmi.bot.gateway.common.security.RateLimiterService;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * Enhanced Authentication Controller with Separate Endpoints for Different User Types
 * Provides enterprise-grade authentication with isolated flows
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
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ApiResponse.error("Too many login attempts. Please try again later."));
        }
        
        // Smart routing based on user type
        try {
            // Check if user is superadmin
            if (authenticationService.isSuperadminUser(request.getUsername())) {
                log.debug("Routing to superadmin authentication for user: {}", request.getUsername());
                var result = authenticationService.authenticateSuperadmin(
                    request.getUsername(), 
                    request.getPassword(), 
                    clientIp
                );
                return result.isSuccess() 
                    ? ResponseEntity.ok(result)
                    : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
            } else {
                // Regular user authentication
                log.debug("Routing to regular user authentication for user: {}", request.getUsername());
                var result = authenticationService.authenticateRegularUser(
                    request.getUsername(), 
                    request.getPassword(), 
                    clientIp
                );
                return result.isSuccess() 
                    ? ResponseEntity.ok(result)
                    : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
            }
        } catch (Exception e) {
            log.error("Error during smart login routing", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Internal server error during authentication"));
        }
    }

    @PostMapping("/refresh")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<AuthenticationResult>> refreshToken(@RequestBody java.util.Map<String, String> body) {
        String refreshToken = body != null ? body.get("refreshToken") : null;
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("refreshToken is required"));
        }
        try {
            var result = authenticationService.refreshAccessToken(refreshToken);
            return result.isSuccess() ? ResponseEntity.ok(result) : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        } catch (Exception e) {
            log.error("Error refreshing token", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("Failed to refresh token"));
        }
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        try {
            String token = null;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring(7);
            }
            authenticationService.logout(token, SecurityUtils.getCurrentUsername());
            return ResponseEntity.ok(ApiResponse.success("Logged out"));
        } catch (Exception e) {
            log.error("Error during logout", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("Failed to logout"));
        }
    }

    // Superadmin management endpoints
    @PostMapping("/superadmin/change-password")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<ApiResponse<Void>> changeSuperadminPassword(@Valid @RequestBody PasswordChangeRequest request,
                                                             HttpServletRequest httpRequest) {
        var result = authenticationService.changeSuperadminPassword(
            request.getUsername(), request.getCurrentPassword(), request.getNewPassword(), SecurityUtils.getCurrentUsername());
        return result.isSuccess() ? ResponseEntity.ok(ApiResponse.success("Password changed successfully"))
            : ResponseEntity.badRequest().body(result);
    }

    @PostMapping("/superadmin/{username}/unlock")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<ApiResponse<Void>> unlockSuperadminAccount(@PathVariable String username) {
        var result = authenticationService.unlockSuperadminAccount(username, SecurityUtils.getCurrentUsername());
        return result.isSuccess() ? ResponseEntity.ok(ApiResponse.success("Account unlocked successfully"))
            : ResponseEntity.badRequest().body(result);
    }


    // Regular user endpoints

    // Admin endpoints
    @PostMapping("/users/{username}/reset-password")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    public ResponseEntity<ApiResponse<PasswordResetResult>> resetUserPassword(@PathVariable String username) {
        var result = authenticationService.resetUserPassword(username, SecurityUtils.getCurrentUsername());
        return result.isSuccess() ? ResponseEntity.ok(result)
            : ResponseEntity.badRequest().body(result);
    }

    // Health
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Object>> healthCheck() {
        var policy = authenticationService.getSecurityPolicy(false);
        return ResponseEntity.ok(ApiResponse.success(
            java.util.Map.of(
                "status", "UP",
                "timestamp", java.time.Instant.now(),
                "securityPolicy", policy != null ? "ACTIVE" : "NOT_FOUND"
            ),
            "Authentication service is healthy"
        ));
    }

    @GetMapping("/superadmin/health")
    public ResponseEntity<ApiResponse<Object>> superadminHealthCheck() {
        return ResponseEntity.ok(ApiResponse.success(
            java.util.Map.of(
                "status", "UP",
                "userType", "SUPERADMIN",
                "timestamp", java.time.Instant.now()
            ),
            "Superadmin authentication service is healthy"
        ));
    }

    @GetMapping("/regular/health")
    public ResponseEntity<ApiResponse<Object>> regularUserHealthCheck() {
        return ResponseEntity.ok(ApiResponse.success(
            java.util.Map.of(
                "status", "UP",
                "userType", "REGULAR_USER",
                "timestamp", java.time.Instant.now()
            ),
            "Regular user authentication service is healthy"
        ));
    }

    @GetMapping("/superadmin/profile")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<ApiResponse<Object>> getSuperadminProfile() {
        String username = SecurityUtils.getCurrentUsername();
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("username", username);
        data.put("userType", "SUPERADMIN");
        return ResponseEntity.ok(ApiResponse.success(data, "Superadmin profile"));
    }

    @GetMapping("/regular/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Object>> getRegularUserProfile() {
        String username = SecurityUtils.getCurrentUsername();
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("username", username);
        data.put("userType", "REGULAR_USER");
        return ResponseEntity.ok(ApiResponse.success(data, "Regular user profile"));
    }
} 