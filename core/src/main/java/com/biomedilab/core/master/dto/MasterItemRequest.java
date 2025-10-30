package com.biomedilab.core.master.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MasterItemRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotNull
    private Integer sequence;

    @NotNull
    private Boolean isActive;
}


