package com.biomedilab.gateway.rbac.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RoleCreateRequest {

    @NotBlank
    @Size(max = 100)
    private String roleName;

    @Size(max = 255)
    private String roleDescription;

    private Boolean active;
}

