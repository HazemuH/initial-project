package com.biomedilab.common.exception;

import org.springframework.security.core.AuthenticationException;

public class RestrictedException extends AuthenticationException {

    public RestrictedException(String message) {
        super(message);
    }

    public RestrictedException(String message, Throwable cause) {
        super(message, cause);
    }
}

