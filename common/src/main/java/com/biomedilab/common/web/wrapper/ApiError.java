package com.biomedilab.common.web.wrapper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standardized API error representation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    @JsonProperty("field")
    private String field;

    @JsonProperty("code")
    private String code;

    @JsonProperty("message")
    private String message;

    @JsonProperty("rejected_value")
    private Object rejectedValue;

    @JsonProperty("details")
    private String details;

    /**
     * Create a field validation error
     */
    public static ApiError fieldError(String field, String message) {
        ApiError error = new ApiError();
        error.setField(field);
        error.setMessage(message);
        return error;
    }

    /**
     * Create a field validation error with code
     */
    public static ApiError fieldError(String field, String code, String message) {
        ApiError error = new ApiError();
        error.setField(field);
        error.setCode(code);
        error.setMessage(message);
        return error;
    }

    /**
     * Create a field validation error with rejected value
     */
    public static ApiError fieldError(String field, String message, Object rejectedValue) {
        ApiError error = new ApiError();
        error.setField(field);
        error.setMessage(message);
        error.setRejectedValue(rejectedValue);
        return error;
    }

    /**
     * Create a general error
     */
    public static ApiError error(String message) {
        ApiError error = new ApiError();
        error.setMessage(message);
        return error;
    }

    /**
     * Create a general error with code
     */
    public static ApiError error(String code, String message) {
        ApiError error = new ApiError();
        error.setCode(code);
        error.setMessage(message);
        return error;
    }

    /**
     * Create a detailed error
     */
    public static ApiError detailedError(String code, String message, String details) {
        ApiError error = new ApiError();
        error.setCode(code);
        error.setMessage(message);
        error.setDetails(details);
        return error;
    }

    // Manual getters and setters since Lombok is not working
    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getRejectedValue() {
        return rejectedValue;
    }

    public void setRejectedValue(Object rejectedValue) {
        this.rejectedValue = rejectedValue;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
} 