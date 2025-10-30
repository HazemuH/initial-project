package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleMatrixResponse {

    private String roleId;
    private String roleName;
    private String roleDescription;
    private List<ModuleGroupDto> groups;
}


