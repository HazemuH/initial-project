package com.bmi.bot.gateway.user.controller;

import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import com.bmi.bot.gateway.common.util.SecurityUtils;
import com.bmi.bot.gateway.auth.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserProfileController {

    private final ResponseService responseService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile() {
        String username = SecurityUtils.getCurrentUsername();

        UserProfileResponse profile = UserProfileResponse.builder()
            .username(username)
            .build();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken) {
            Jwt jwt = ((JwtAuthenticationToken) auth).getToken();
            Object email = jwt.getClaims().get("email");
            Object fullName = jwt.getClaims().get("full_name");
            Object department = jwt.getClaims().get("department");
            Object employeeId = jwt.getClaims().get("employee_id");
            Object userId = jwt.getClaims().get("user_id");
            profile.setEmail(email != null ? String.valueOf(email) : null);
            profile.setFullName(fullName != null ? String.valueOf(fullName) : null);
            profile.setDepartment(department != null ? String.valueOf(department) : null);
            profile.setEmployeeId(employeeId != null ? String.valueOf(employeeId) : null);
            profile.setId(userId != null ? String.valueOf(userId) : null);
        }

        return ResponseEntity.ok(responseService.success(profile, "Current user profile retrieved successfully"));
    }
} 