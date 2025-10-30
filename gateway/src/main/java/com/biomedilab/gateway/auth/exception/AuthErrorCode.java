package com.biomedilab.gateway.auth.exception;

/**
 * Authentication domain error codes for BusinessException
 */
public enum AuthErrorCode {
    INVALID_CREDENTIALS,
    USER_NOT_FOUND,
    ACCOUNT_INACTIVE,
    ACCOUNT_LOCKED,
    PASSWORD_CHANGE_REQUIRED,
    TOKEN_INVALID,
    TOKEN_EXPIRED,
    TOKEN_BLACKLISTED,
    RATE_LIMITED,
    LDAP_ERROR,
    FORBIDDEN_DOMAIN,
    PASSWORD_POLICY_VIOLATION,
    PASSWORD_RESET_FAILED,
    LOGOUT_FAILED,
    ACCOUNT_NOT_LOCKED,
    INTERNAL_ERROR
}

