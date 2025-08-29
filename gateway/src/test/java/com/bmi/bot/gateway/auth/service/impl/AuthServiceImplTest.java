package com.bmi.bot.gateway.auth.service.impl;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Test class for AuthServiceImpl
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository);
    }

    @Test
    @DisplayName("Should get logged in user successfully")
    void testGetLoggedInUser() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        
        SecurityContextHolder.setContext(securityContext);

        // When
        User result = authService.getLoggedInUser();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(username);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Should get logged in user without authority successfully")
    void testGetLoggedInUserWithoutAuthority() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        
        SecurityContextHolder.setContext(securityContext);

        // When
        User result = authService.getLoggedInUserWithoutAuthority();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(username);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Should throw exception when user not found for getLoggedInUser")
    void testGetLoggedInUserUserNotFound() {
        // Given
        String username = "nonexistentuser";
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        
        SecurityContextHolder.setContext(securityContext);

        // When & Then
        assertThatThrownBy(() -> authService.getLoggedInUser())
            .isInstanceOf(RuntimeException.class)
            .hasMessage("User not found: " + username);
        
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Should throw exception when user not found for getLoggedInUserWithoutAuthority")
    void testGetLoggedInUserWithoutAuthorityUserNotFound() {
        // Given
        String username = "nonexistentuser";
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        
        SecurityContextHolder.setContext(securityContext);

        // When & Then
        assertThatThrownBy(() -> authService.getLoggedInUserWithoutAuthority())
            .isInstanceOf(RuntimeException.class)
            .hasMessage("User not found: " + username);
        
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Should update user on authentication failure")
    void testUpdateUserOnAuthenticationFailed() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        user.setFailedAttempts(0);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        authService.updateUserOnAuthenticationFailed(username);

        // Then
        verify(userRepository).findByUsername(username);
        verify(userRepository).save(user);
        assertThat(user.getFailedAttempts()).isEqualTo(1);
        assertThat(user.getLastFailedAttempt()).isNotNull();
    }

    @Test
    @DisplayName("Should handle authentication failure for non-existent user")
    void testUpdateUserOnAuthenticationFailedUserNotFound() {
        // Given
        String username = "nonexistentuser";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When
        authService.updateUserOnAuthenticationFailed(username);

        // Then
        verify(userRepository).findByUsername(username);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user on authentication success")
    void testUpdateUserOnAuthenticationSuccess() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        user.setFailedAttempts(3);
        user.setLastFailedAttempt(LocalDateTime.now().minusHours(1));
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        authService.updateUserOnAuthenticationSuccess(username);

        // Then
        verify(userRepository).findByUsername(username);
        verify(userRepository).save(user);
        assertThat(user.getFailedAttempts()).isEqualTo(0);
        assertThat(user.getLastSuccessfulLogin()).isNotNull();
    }

    @Test
    @DisplayName("Should handle authentication success for non-existent user")
    void testUpdateUserOnAuthenticationSuccessUserNotFound() {
        // Given
        String username = "nonexistentuser";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When
        authService.updateUserOnAuthenticationSuccess(username);

        // Then
        verify(userRepository).findByUsername(username);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should handle multiple authentication failures")
    void testMultipleAuthenticationFailures() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        user.setFailedAttempts(0);
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        authService.updateUserOnAuthenticationFailed(username);
        authService.updateUserOnAuthenticationFailed(username);
        authService.updateUserOnAuthenticationFailed(username);

        // Then
        verify(userRepository, times(3)).findByUsername(username);
        verify(userRepository, times(3)).save(user);
        assertThat(user.getFailedAttempts()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should handle authentication success after failures")
    void testAuthenticationSuccessAfterFailures() {
        // Given
        String username = "testuser";
        User user = createTestUser(username);
        user.setFailedAttempts(2);
        user.setLastFailedAttempt(LocalDateTime.now().minusMinutes(30));
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            // The save operation should return the updated user
            return savedUser;
        });

        // When
        authService.updateUserOnAuthenticationSuccess(username);

        // Then
        verify(userRepository).findByUsername(username);
        verify(userRepository).save(user);
        assertThat(user.getFailedAttempts()).isEqualTo(0);
        assertThat(user.getLastSuccessfulLogin()).isNotNull();
        assertThat(user.getLastFailedAttempt()).isNull(); // Should be reset to null
    }

    @Test
    @DisplayName("Should handle null username for authentication failure")
    void testUpdateUserOnAuthenticationFailedNullUsername() {
        // When
        authService.updateUserOnAuthenticationFailed(null);

        // Then
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Should handle null username for authentication success")
    void testUpdateUserOnAuthenticationSuccessNullUsername() {
        // When
        authService.updateUserOnAuthenticationSuccess(null);

        // Then
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Should handle empty username for authentication failure")
    void testUpdateUserOnAuthenticationFailedEmptyUsername() {
        // When
        authService.updateUserOnAuthenticationFailed("");

        // Then
        verify(userRepository).findByUsername("");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should handle empty username for authentication success")
    void testUpdateUserOnAuthenticationSuccessEmptyUsername() {
        // When
        authService.updateUserOnAuthenticationSuccess("");

        // Then
        verify(userRepository).findByUsername("");
        verify(userRepository, never()).save(any(User.class));
    }

    private User createTestUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setFullName("Test User");
        user.setDepartment("IT");
        user.setEmployeeId("EMP001");
        user.setUserType("REGULAR_USER");
        user.setIsActive(true);
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
} 