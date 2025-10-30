package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Represents a single action in a module row, optionally bound to a permissionId
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleActionItemDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;          // e.g., ALL, VIEW, ADD, EDIT, DELETE, REVIEW
    private String name;          // display label
    private String permissionId;  // may be null for ALL or when not defined
    private Boolean checked;      // optional, used in role matrix view
}


