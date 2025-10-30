package com.biomedilab.common.web.wrapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EntityErrorDTO {

    private String field;
    private String message;
}
