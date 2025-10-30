package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Group of modules for UI grouping
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleGroupDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;         // e.g., PL, CC, ACCOUNT
    private String name;         // display
    private List<ModuleDto> modules;
}


