package com.biomedilab.core.master.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterItemResponse {
    private String id;
    private String code;
    private String name;
    private Integer sequence;
    private Boolean isActive;
    // Specific to loan tenors
    private Integer months;
    // Audit fields
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}


