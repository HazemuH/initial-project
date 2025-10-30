package com.biomedilab.gateway.auth.service.impl;

import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.gateway.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    
    @Override
    public User getLoggedInUser() {
        User user = getCurrentUser();
        // Here you can add role loading logic if needed
        return user;
    }
    
    @Override
    public User getLoggedInUserWithoutAuthority() {
        User user = getCurrentUser();
        // Here you can add role loading logic without sensitive details if needed
        return user;
    }
    
    @Override
    public void updateUserOnAuthenticationFailed(String username) {
        if (username == null) {
            return;
        }
        userRepository.findByUsername(username).ifPresent(user -> {
            user.incrementFailedAttempts();
            userRepository.save(user);
            log.warn("Authentication failed for user: {}", username);
        });
    }
    
    @Override
    public void updateUserOnAuthenticationSuccess(String username) {
        if (username == null) {
            return;
        }
        userRepository.findByUsername(username).ifPresent(user -> {
            user.recordSuccessfulLogin();
            userRepository.save(user);
            log.info("Authentication successful for user: {}", username);
        });
    }
    
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
} 