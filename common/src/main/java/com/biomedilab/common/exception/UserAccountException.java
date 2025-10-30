package com.biomedilab.common.exception;

/**
 * User account related exceptions
 */
public class UserAccountException {

    public static class UserPasswordIsNotSetException extends BaseAuthenticationException {
        public UserPasswordIsNotSetException(String username) {
            super(
                "User password is not set: " + username,
                "USER_PASSWORD_NOT_SET",
                "User password is not set. Please contact administrator."
            );
        }
    }

    public static class UserAccountLockedException extends BaseAuthenticationException {
        public UserAccountLockedException(String username) {
            super(
                "User account is locked: " + username,
                "USER_ACCOUNT_LOCKED",
                "Your account has been locked due to multiple failed login attempts. Please contact administrator."
            );
        }
    }

    public static class UserAccountDisabledException extends BaseAuthenticationException {
        public UserAccountDisabledException(String username) {
            super(
                "User account is disabled: " + username,
                "USER_ACCOUNT_DISABLED",
                "Your account has been disabled. Please contact administrator."
            );
        }
    }

    public static class UserAccountExpiredException extends BaseAuthenticationException {
        public UserAccountExpiredException(String username) {
            super(
                "User account has expired: " + username,
                "USER_ACCOUNT_EXPIRED",
                "Your account has expired. Please contact administrator."
            );
        }
    }

    public static class UserNotFoundException extends BaseAuthenticationException {
        public UserNotFoundException(String message) {
            super(
                message,
                "USER_NOT_FOUND",
                "User not found. Please check the provided information."
            );
        }
    }
} 