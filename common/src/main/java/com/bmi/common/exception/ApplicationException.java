package com.bmi.common.exception;

import com.bmi.common.error.ErrorCode;
import org.apache.commons.lang.ArrayUtils;

import java.util.Arrays;

public class ApplicationException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object[] args;

    public ApplicationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.args = null;
    }

    public ApplicationException(ErrorCode errorCode, String message, Object[] args) {
        super(message);
        this.errorCode = errorCode;
        this.args = ArrayUtils.isEmpty(args) ? null : args;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Object[] getArgs() {
        if (args != null) {
            return Arrays.copyOf(args, args.length);
        } else {
            return null;
        }
    }

}
