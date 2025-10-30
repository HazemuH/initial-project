package com.biomedilab.gateway.rbac.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleMatrixUpdateRequest {

    @NotEmpty
    private List<ModuleUpdateItem> modules;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleUpdateItem {
        private String moduleCode;
        private Set<String> actions;       // optional if permissionIds provided
        private Set<String> permissionIds; // optional; backend resolves whichever provided
    }
}


