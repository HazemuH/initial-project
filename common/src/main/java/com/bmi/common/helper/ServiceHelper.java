package com.bmi.common.helper;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.bmi.common.error.ErrorCode;
import com.bmi.common.error.message.MessageSourceService;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.exception.DataNotFoundException;
import com.bmi.common.exception.DataNotFoundWithCodeException;
import com.bmi.common.exception.DataNotFoundWithNameException;
import com.bmi.common.web.controller.BaseErrorHandler;
import com.bmi.common.web.wrapper.EntityResponse;
import com.bmi.common.web.wrapper.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.util.StringUtils;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
@Component
public class ServiceHelper {

    private static final String CONSTRAINT_ALREADY_EXISTS = "constraintViolation.alreadyExists";
    private static final String CONSTRAINT_NAME_FORMAT = "constraintViolation.%s";
    private static final String CONSTRAINT_MESSAGE_FORMAT = "%s %s";

    private final MessageSourceService messageSourceService;

    public ServiceHelper(MessageSourceService messageSourceService) {
        this.messageSourceService = messageSourceService;
    }

    @Transactional(propagation = Propagation.NEVER)
    public <T> EntityResponse multiple(Consumer<T> action, List<T> ids, Function<T, String> transformer) {
        List<Response> successEntities = new ArrayList<>();
        List<Response> failEntities = new ArrayList<>();
        for (T id : ids) {
            Response entity = new Response(transformer.apply(id));
            try {
                action.accept(id);
                successEntities.add(entity);
            } catch (Exception ex) {
                log.info(ex.getMessage(), ex);
                setErrorMessage(entity, ex);
                failEntities.add(entity);
            }
        }
        return new EntityResponse(successEntities, failEntities);
    }

    @Transactional(propagation = Propagation.NEVER)
    public <T extends String> EntityResponse multiple(Consumer<T> action, List<T> ids) {
        return multiple(action, ids, id -> id);
    }

    public String getErrorMessage(Exception e) {
        Throwable throwable = (e instanceof RuntimeException && e.getCause() instanceof JsonMappingException)
            ? ExceptionUtils.getRootCause(e) : e;

        if (throwable instanceof DataNotFoundException) {
            return getLocalizedErrorMessage((DataNotFoundException) throwable);
        } else if (throwable instanceof DataIntegrityViolationException) {
            DataIntegrityViolationException exception = (DataIntegrityViolationException) throwable;
            if (exception.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
                String translatedConstraintName =
                    getTranslatedConstraintViolationErrorMessage(exception);
                if (!StringUtils.isEmpty(translatedConstraintName)) {
                    return String.format(CONSTRAINT_MESSAGE_FORMAT, translatedConstraintName,
                        getLocalizedErrorMessage(CONSTRAINT_ALREADY_EXISTS, "already exists"));
                }
            }
            return getLocalizedErrorMessage(BaseErrorHandler.handleDataIntegrity(exception));
        } else if (throwable instanceof ApplicationException) {
            ApplicationException exception = (ApplicationException) throwable;
            return getLocalizedErrorMessage(exception.getErrorCode(), exception.getArgs());
        } else if (throwable instanceof ConstraintViolationException) {
            ConstraintViolationException exception = (ConstraintViolationException) throwable;
            ConstraintViolation violation = exception.getConstraintViolations().iterator().next();
            return violation.getPropertyPath().toString() + " " + violation.getMessage();
        } else {
            return throwable.getMessage();
        }
    }

    public String getLocalizedErrorMessage(String errorCode, String[] message) {
        return messageSourceService.getLocalizedErrorMessage(errorCode, message);
    }

    public String getLocalizedErrorMessage(final String key, final String defaultMessage) {
        return messageSourceService.getLocalizedErrorMessage(key, defaultMessage);
    }

    private String getEntityName(Class<?> clazz) {
        return messageSourceService.getLocalizedEntityName(clazz);
    }

    private String getLocalizedErrorMessage(ErrorCode errorCode, Object... args) {
        return messageSourceService.getLocalizedErrorMessage(errorCode.getCode(), args);
    }

    private String getLocalizedErrorMessage(DataNotFoundException ex) {
        String entityName = getEntityName(ex.getClazz());
        if (ex instanceof DataNotFoundWithNameException) {
            return getLocalizedErrorMessage(ex.getErrorCode(), entityName,
                ((DataNotFoundWithNameException) ex).getName());
        } else if (ex instanceof DataNotFoundWithCodeException) {
            return getLocalizedErrorMessage(ex.getErrorCode(), entityName,
                ((DataNotFoundWithCodeException) ex).getCode());
        } else {
            return getLocalizedErrorMessage(ex.getErrorCode(), entityName);
        }
    }

    private String getTranslatedConstraintViolationErrorMessage(DataIntegrityViolationException exception) {
        org.hibernate.exception.ConstraintViolationException cause =
            (org.hibernate.exception.ConstraintViolationException) exception.getCause();
        String constraintName = cause.getConstraintName();
        return getLocalizedErrorMessage(String.format(CONSTRAINT_NAME_FORMAT, constraintName), "");
    }

    private void setErrorMessage(Response response, Exception e) {
        response.setMessage(getErrorMessage(e));
    }
}