package com.biomedilab.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Test controller for integration tests
 */
@RestController
@RequestMapping("/api/v1")
@Deprecated // Test support only
@SuppressWarnings("PMD.TestClassWithoutTestCases")
public class TestController {
    
    @GetMapping("/auth/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
    
    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, String>> login() {
        return ResponseEntity.ok(Map.of("message", "Login successful"));
    }
    
    @GetMapping("/users/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> getCurrentUser() {
        return ResponseEntity.ok(Map.of("username", "testuser"));
    }
    
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getAdminUsers() {
        return ResponseEntity.ok(Map.of("users", "admin users"));
    }
} 