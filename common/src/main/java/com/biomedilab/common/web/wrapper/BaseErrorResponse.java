package com.biomedilab.common.web.wrapper;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BaseErrorResponse {

    protected String code;
    protected String message;
    protected Integer status;
    protected String timestamp;
}
