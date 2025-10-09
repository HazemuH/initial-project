package com.bmi.bot.core.systemparam.dto;

import com.bmi.bot.core.systemparam.entity.SystemParamType;
import lombok.Data;

@Data
public class SystemParamUpdateRequest {

    private SystemParamType type;

    private String value;

    private String description;

    private Boolean active;
}


