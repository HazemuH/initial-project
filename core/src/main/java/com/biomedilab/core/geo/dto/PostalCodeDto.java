package com.biomedilab.core.geo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostalCodeDto {
    private String code;
    private String areaName;
    private Boolean covered;
}




