package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Module row comprising a set of actions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;           // e.g., PL_NEED_CHECK
    private String name;           // display
    private List<ModuleActionItemDto> actions;
}


