package com.bmi.common.constant;

/**
 * Security constants for BOT API
 * Centralized security configuration values
 * Note: Most values are now configurable via security policies
 */
public final class SecurityConstants {

    private SecurityConstants() {
        // Utility class - prevent instantiation
    }

    // Authentication Error Codes
    public static final String ERROR_USER_PASSWORD_NOT_SET = "USER_PASSWORD_NOT_SET";
    public static final String ERROR_USER_ACCOUNT_LOCKED = "USER_ACCOUNT_LOCKED";
    public static final String ERROR_USER_ACCOUNT_DISABLED = "USER_ACCOUNT_DISABLED";
    public static final String ERROR_USER_ACCOUNT_EXPIRED = "USER_ACCOUNT_EXPIRED";
    public static final String ERROR_INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ERROR_ACCOUNT_LOCKED = "ACCOUNT_LOCKED";
    public static final String ERROR_ACCOUNT_DISABLED = "ACCOUNT_DISABLED";

    // Security Policy Defaults (fallback values)
    // These are used when security policies are not available
    public static final int DEFAULT_MAX_FAILED_ATTEMPTS = 5;
    public static final int DEFAULT_MIN_IDLE_TIME_MINUTES = 15;
    public static final int DEFAULT_ACCOUNT_LOCKOUT_DURATION_MINUTES = 30;
    public static final int DEFAULT_PASSWORD_EXPIRY_DAYS = 90;
    public static final int DEFAULT_SESSION_TIMEOUT_MINUTES = 15;
    public static final int DEFAULT_REFRESH_TOKEN_VALIDITY_DAYS = 14;
    public static final int DEFAULT_ACCESS_TOKEN_VALIDITY_MINUTES = 15;

    // Security Policy Constraints
    public static final int MIN_MAX_FAILED_ATTEMPTS = 1;
    public static final int MAX_MAX_FAILED_ATTEMPTS = 20;
    public static final int MIN_MIN_IDLE_TIME_MINUTES = 1;
    public static final int MAX_MIN_IDLE_TIME_MINUTES = 1440; // 24 hours
    public static final int MIN_ACCOUNT_LOCKOUT_DURATION_MINUTES = 1;
    public static final int MAX_ACCOUNT_LOCKOUT_DURATION_MINUTES = 1440; // 24 hours
    public static final int MIN_PASSWORD_EXPIRY_DAYS = 1;
    public static final int MAX_PASSWORD_EXPIRY_DAYS = 365;
    public static final int MIN_SESSION_TIMEOUT_MINUTES = 1;
    public static final int MAX_SESSION_TIMEOUT_MINUTES = 1440; // 24 hours
    public static final int MIN_REFRESH_TOKEN_VALIDITY_DAYS = 1;
    public static final int MAX_REFRESH_TOKEN_VALIDITY_DAYS = 365;
    public static final int MIN_ACCESS_TOKEN_VALIDITY_MINUTES = 1;
    public static final int MAX_ACCESS_TOKEN_VALIDITY_MINUTES = 1440; // 24 hours

    // JWT Configuration
    public static final String JWT_ISSUER = "BOT-API";
    public static final String JWT_AUDIENCE = "BOT-API-Users";
    public static final String JWT_SUBJECT_PREFIX = "BOT_USER_";

    // Session Configuration
    public static final int MAX_SESSIONS_PER_USER = 1;
    public static final int SESSION_TIMEOUT_SECONDS = 900; // 15 minutes
    public static final int REMEMBER_ME_VALIDITY_SECONDS = 1209600; // 14 days

    // Rate Limiting
    public static final int RATE_LIMIT_REQUESTS_PER_MINUTE = 60;
    public static final int RATE_LIMIT_BURST_SIZE = 10;

    // Password Policy
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 128;
    public static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";

    // Audit Constants
    public static final String AUDIT_SOURCE_BOT_API = "BOT_API";
    public static final String AUDIT_ACTION_LOGIN = "LOGIN";
    public static final String AUDIT_ACTION_LOGOUT = "LOGOUT";
    public static final String AUDIT_ACTION_LOGIN_FAILED = "LOGIN_FAILED";
    public static final String AUDIT_ACTION_PASSWORD_CHANGE = "PASSWORD_CHANGE";
    public static final String AUDIT_ACTION_ACCOUNT_LOCK = "ACCOUNT_LOCK";
    public static final String AUDIT_ACTION_ACCOUNT_UNLOCK = "ACCOUNT_UNLOCK";

    // HTTP Security Headers
    public static final String SECURITY_HEADER_X_FRAME_OPTIONS = "DENY";
    public static final String SECURITY_HEADER_X_CONTENT_TYPE_OPTIONS = "nosniff";
    public static final String SECURITY_HEADER_X_XSS_PROTECTION = "1; mode=block";
    public static final String SECURITY_HEADER_STRICT_TRANSPORT_SECURITY = "max-age=31536000; includeSubDomains";

    // CORS Configuration
    public static final String[] ALLOWED_ORIGINS = {"*"};
    public static final String[] ALLOWED_METHODS = {"GET", "POST", "PUT", "DELETE", "OPTIONS"};
    public static final String[] ALLOWED_HEADERS = {"*"};
    public static final int CORS_MAX_AGE = 3600;

    // Validation Messages
    public static final String MSG_USERNAME_REQUIRED = "Username is required";
    public static final String MSG_USERNAME_LENGTH = "Username must be between 3 and 128 characters";
    public static final String MSG_EMAIL_INVALID = "Email must be valid";
    public static final String MSG_EMAIL_LENGTH = "Email must not exceed 255 characters";
    public static final String MSG_PASSWORD_REQUIRED = "Password is required";
    public static final String MSG_PASSWORD_LENGTH = "Password must be between 8 and 128 characters";
    public static final String MSG_PASSWORD_PATTERN = "Password must contain at least one digit, lowercase, uppercase, and special character";

    // Security Policy Names
    public static final String DEFAULT_SECURITY_POLICY_NAME = "DEFAULT_POLICY";
    public static final String STRICT_SECURITY_POLICY_NAME = "STRICT_POLICY";
    public static final String RELAXED_SECURITY_POLICY_NAME = "RELAXED_POLICY";
} 