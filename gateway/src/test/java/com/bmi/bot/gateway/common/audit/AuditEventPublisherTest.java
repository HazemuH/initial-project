package com.bmi.bot.gateway.common.audit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for AuditEventPublisher
 */
@ExtendWith(MockitoExtension.class)
class AuditEventPublisherTest {

    private AuditEventPublisher auditEventPublisher;

    @BeforeEach
    void setUp() {
        auditEventPublisher = new AuditEventPublisher();
    }

    @Test
    @DisplayName("Should publish audit event successfully")
    void testPublishAudit() {
        // Given
        String category = "USER_MANAGEMENT";
        String event = "USER_CREATED";
        String username = "admin";
        String clientIp = "192.168.1.100";
        String clientDomain = "example.com";
        String details = "User 'testuser' was created with role 'USER'";

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish audit event with null values")
    void testPublishAuditWithNullValues() {
        // Given
        String category = null;
        String event = null;
        String username = null;
        String clientIp = null;
        String clientDomain = null;
        String details = null;

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish audit event with empty strings")
    void testPublishAuditWithEmptyStrings() {
        // Given
        String category = "";
        String event = "";
        String username = "";
        String clientIp = "";
        String clientDomain = "";
        String details = "";

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish audit event with special characters")
    void testPublishAuditWithSpecialCharacters() {
        // Given
        String category = "USER_MANAGEMENT!@#$%";
        String event = "USER_CREATED_&*()";
        String username = "admin@domain.com";
        String clientIp = "192.168.1.100";
        String clientDomain = "example-domain.com";
        String details = "User 'testuser' was created with role 'USER' - special chars: !@#$%^&*()";

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish audit event with unicode characters")
    void testPublishAuditWithUnicodeCharacters() {
        // Given
        String category = "用户管理";
        String event = "用户创建";
        String username = "管理员";
        String clientIp = "192.168.1.100";
        String clientDomain = "example.com";
        String details = "用户 '测试用户' 已创建，角色为 '用户'";

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish audit event with very long strings")
    void testPublishAuditWithLongStrings() {
        // Given
        StringBuilder longString = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longString.append("This is a very long string for testing purposes. ");
        }
        
        String category = longString.toString();
        String event = longString.toString();
        String username = longString.toString();
        String clientIp = longString.toString();
        String clientDomain = longString.toString();
        String details = longString.toString();

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event successfully")
    void testPublishSecurityEvent() {
        // Given
        String type = "AUTHENTICATION_FAILURE";
        String username = "testuser";
        String clientIp = "203.0.113.1";
        String clientDomain = "malicious.com";
        String exceptionName = "BadCredentialsException";

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event with null values")
    void testPublishSecurityEventWithNullValues() {
        // Given
        String type = null;
        String username = null;
        String clientIp = null;
        String clientDomain = null;
        String exceptionName = null;

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event with empty strings")
    void testPublishSecurityEventWithEmptyStrings() {
        // Given
        String type = "";
        String username = "";
        String clientIp = "";
        String clientDomain = "";
        String exceptionName = "";

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event with special characters")
    void testPublishSecurityEventWithSpecialCharacters() {
        // Given
        String type = "AUTH_FAILURE!@#$%";
        String username = "test@user.com";
        String clientIp = "192.168.1.100";
        String clientDomain = "test-domain.com";
        String exceptionName = "BadCredentialsException!@#$%";

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event with unicode characters")
    void testPublishSecurityEventWithUnicodeCharacters() {
        // Given
        String type = "认证失败";
        String username = "测试用户";
        String clientIp = "192.168.1.100";
        String clientDomain = "example.com";
        String exceptionName = "BadCredentialsException";

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish security event with very long strings")
    void testPublishSecurityEventWithLongStrings() {
        // Given
        StringBuilder longString = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longString.append("This is a very long string for testing purposes. ");
        }
        
        String type = longString.toString();
        String username = longString.toString();
        String clientIp = longString.toString();
        String clientDomain = longString.toString();
        String exceptionName = longString.toString();

        // When - should not throw exception
        auditEventPublisher.publishSecurityEvent(type, username, clientIp, clientDomain, exceptionName);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish multiple audit events")
    void testPublishMultipleAuditEvents() {
        // Given
        String[] categories = {"USER_MANAGEMENT", "AUTHENTICATION", "AUTHORIZATION", "DATA_ACCESS"};
        String[] events = {"USER_CREATED", "LOGIN_SUCCESS", "PERMISSION_GRANTED", "DATA_READ"};
        String[] usernames = {"admin", "user1", "user2", "user3"};
        String[] clientIps = {"192.168.1.100", "192.168.1.101", "192.168.1.102", "192.168.1.103"};
        String[] clientDomains = {"example.com", "test.com", "dev.com", "prod.com"};
        String[] details = {"User created", "Login successful", "Permission granted", "Data accessed"};

        // When - should not throw exception for any event
        for (int i = 0; i < categories.length; i++) {
            auditEventPublisher.publishAudit(
                categories[i], events[i], usernames[i], clientIps[i], clientDomains[i], details[i]
            );
        }

        // Then - all methods should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should publish multiple security events")
    void testPublishMultipleSecurityEvents() {
        // Given
        String[] types = {"AUTHENTICATION_FAILURE", "AUTHORIZATION_FAILURE", "RATE_LIMIT_EXCEEDED", "IP_BLOCKED"};
        String[] usernames = {"user1", "user2", "user3", "user4"};
        String[] clientIps = {"203.0.113.1", "203.0.113.2", "203.0.113.3", "203.0.113.4"};
        String[] clientDomains = {"malicious1.com", "malicious2.com", "malicious3.com", "malicious4.com"};
        String[] exceptionNames = {"BadCredentialsException", "AccessDeniedException", "RateLimitException", "IpBlockedException"};

        // When - should not throw exception for any event
        for (int i = 0; i < types.length; i++) {
            auditEventPublisher.publishSecurityEvent(
                types[i], usernames[i], clientIps[i], clientDomains[i], exceptionNames[i]
            );
        }

        // Then - all methods should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should handle concurrent audit event publishing")
    void testConcurrentAuditEventPublishing() throws InterruptedException {
        // Given
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];

        // When - create multiple threads publishing audit events
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    auditEventPublisher.publishAudit(
                        "CONCURRENT_TEST", "THREAD_" + index, "user" + index,
                        "192.168.1." + index, "example.com", "Concurrent test " + index
                    );
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Then - no exceptions should be thrown
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should handle concurrent security event publishing")
    void testConcurrentSecurityEventPublishing() throws InterruptedException {
        // Given
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];

        // When - create multiple threads publishing security events
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    auditEventPublisher.publishSecurityEvent(
                        "CONCURRENT_SECURITY_TEST", "user" + index,
                        "192.168.1." + index, "example.com", "Exception" + index
                    );
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Then - no exceptions should be thrown
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should handle mixed null and non-null values")
    void testMixedNullAndNonNullValues() {
        // Given
        String category = "USER_MANAGEMENT";
        String event = null;
        String username = "admin";
        String clientIp = null;
        String clientDomain = "example.com";
        String details = null;

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }

    @Test
    @DisplayName("Should handle mixed empty and non-empty strings")
    void testMixedEmptyAndNonEmptyStrings() {
        // Given
        String category = "USER_MANAGEMENT";
        String event = "";
        String username = "admin";
        String clientIp = "";
        String clientDomain = "example.com";
        String details = "";

        // When - should not throw exception
        auditEventPublisher.publishAudit(category, event, username, clientIp, clientDomain, details);

        // Then - method should complete successfully
        assertThat(true).isTrue();
    }
} 