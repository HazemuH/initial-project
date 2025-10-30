package com.biomedilab.common.web.controller;

import com.biomedilab.common.error.CommonErrorCode;
import com.biomedilab.common.error.ErrorCode;
import com.biomedilab.common.error.message.MessageSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

public class BaseErrorHandler {

    private static final String DUPLICATE = "Duplicate entry";
    private static final String USED = "Cannot delete or update";

    @Autowired
    protected MessageSourceService messageSourceService;

    public static ErrorCode handleDataIntegrity(DataIntegrityViolationException ex) {
        if (ex.getRootCause().getMessage().contains(DUPLICATE)) {
            return CommonErrorCode.DATA_ALREADY_EXIST;
        } else if (ex.getRootCause().getMessage().contains(USED)) {
            return CommonErrorCode.DATA_IS_USED;
        } else {
            return CommonErrorCode.REFERENCE_EXCEPTION;
        }
    }
}
