package com.bmi.common.exception;

import com.bmi.common.enums.ApprovalStatus;
import com.bmi.common.error.ErrorCode;
import org.apache.commons.lang.ArrayUtils;

import java.util.Arrays;

public class ApprovalStatusException extends RuntimeException {

    private final ApprovalStatus approvalStatus;
    private final ErrorCode errorCode;
    private final Object[] args;

    public ApprovalStatusException(ErrorCode errorCode, ApprovalStatus approvalStatus, Object[] args) {
        this.approvalStatus = approvalStatus;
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

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }
}