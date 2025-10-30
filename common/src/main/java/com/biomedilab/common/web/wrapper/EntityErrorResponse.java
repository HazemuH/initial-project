package com.biomedilab.common.web.wrapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
public class EntityErrorResponse extends BaseErrorResponse {

    private List<EntityErrorDTO> errors;
}
