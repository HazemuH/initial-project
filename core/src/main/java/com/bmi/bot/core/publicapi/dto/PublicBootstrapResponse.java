package com.bmi.bot.core.publicapi.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PublicBootstrapResponse {
    private String configVersion;
    private ProductInfo product;
    private Schema schema;
    private UploadSection upload;
    private Map<String, Object> masters;
    private Flags flags;
    private Map<String, Object> additionalProperties;

    @Data
    public static class ProductInfo {
        private Category category;
        private Variant variant;
    }

    @Data
    public static class Category {
        private String code;
        private String name;
        private String instructionHtml;
        private String tncHtml;
        private List<StepOutline> steps;
    }

    @Data
    public static class Variant {
        private String code;
        private String name;
        private String instructionHtml;
        private String tncHtml;
    }

    @Data
    public static class StepOutline {
        private Integer stepNumber;
        private String description;
    }

    @Data
    public static class Schema {
        private List<SchemaStep> steps;
        private List<SchemaField> fields;
    }

    @Data
    public static class SchemaStep {
        private String key;
        private String title;
        private Integer order;
    }

    @Data
    public static class SchemaField {
        private String key;
        private String stepKey;
        private String label;
        private String type;
        private boolean required;
        private Integer order;
        private Map<String, Object> validations;
        private Map<String, Object> visibility;
        private Map<String, Object> options;
        private Map<String, Object> fileConstraints;
        private Map<String, Object> ui;
        private Boolean adminEditable;
        private Boolean revisableByCustomer;
        private Map<String, Object> sensitivity;
    }

    @Data
    public static class UploadSection {
        private List<String> required;
        private List<String> optional;
        private Map<String, Object> constraints;
    }

    @Data
    public static class Flags {
        private boolean emailOtpEnabled;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String key, Object value) {
        if (this.additionalProperties == null) {
            this.additionalProperties = new HashMap<>();
        }
        this.additionalProperties.put(key, value);
    }

    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }
}


