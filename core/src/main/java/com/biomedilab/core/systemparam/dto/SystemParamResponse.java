package com.biomedilab.core.systemparam.dto;

import com.biomedilab.core.systemparam.entity.SystemParamType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SystemParamResponse {
    private String id;
    private String key;
    private SystemParamType type;
    private String value;
    private String description;
    private Boolean active;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


