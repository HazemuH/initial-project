package com.biomedilab.common.web.controller;

import com.biomedilab.common.error.CommonErrorCode;
import com.biomedilab.common.error.ErrorCode;
import com.biomedilab.common.web.wrapper.EntityErrorDTO;
import com.biomedilab.common.web.wrapper.EntityErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class EntityErrorHandler extends BaseErrorHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ResponseBody
    public EntityErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.info(ex.getMessage(), ex);
        return this.createFormErrorResponse(HttpStatus.BAD_REQUEST, CommonErrorCode.INVALID_INPUT,
            ex.getBindingResult().getFieldErrors());
    }

    private EntityErrorResponse createFormErrorResponse(HttpStatus status, ErrorCode errorCode,
        List<FieldError> fieldErrors) {
        EntityErrorResponse errorResponse = new EntityErrorResponse();
        errorResponse.setStatus(status.value());
        errorResponse.setCode(errorCode.getCode());
        errorResponse.setErrors(populateErrorField(fieldErrors));
        return errorResponse;
    }

    private List<EntityErrorDTO> populateErrorField(List<FieldError> fieldErrors) {
        List<EntityErrorDTO> formErrorDTOs = new ArrayList<>();
        for (FieldError fieldError : fieldErrors) {
            log.debug("Adding error field: {} message: {}", fieldError.getField(), fieldError.getDefaultMessage());
            formErrorDTOs.add(new EntityErrorDTO(fieldError.getField(), fieldError.getDefaultMessage()));
        }
        return formErrorDTOs;
    }
}
