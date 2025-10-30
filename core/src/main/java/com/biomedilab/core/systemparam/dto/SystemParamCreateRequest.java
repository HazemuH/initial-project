package com.biomedilab.core.systemparam.dto;

import com.biomedilab.core.systemparam.entity.SystemParamType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SystemParamCreateRequest {

    @NotBlank
    @Pattern(regexp = "^[a-z0-9._-]+$")
    private String key;

    @jakarta.validation.constraints.NotNull
    private SystemParamType type;

    @NotBlank
    private String value;

    private String description;

    private Boolean active;
}


