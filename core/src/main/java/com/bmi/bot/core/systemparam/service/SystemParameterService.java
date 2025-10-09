package com.bmi.bot.core.systemparam.service;

import com.bmi.bot.core.systemparam.dto.SystemParamCreateRequest;
import com.bmi.bot.core.systemparam.dto.SystemParamResponse;
import com.bmi.bot.core.systemparam.dto.SystemParamUpdateRequest;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SystemParameterService {
    Page<SystemParamResponse> list(Criteria criteria, Pageable pageable);
    SystemParamResponse getById(String id);
    SystemParamResponse create(SystemParamCreateRequest request);
    SystemParamResponse update(String id, SystemParamUpdateRequest request);
    void delete(String id);

    // Convenience getters for runtime usage
    String getString(String key, String defaultValue);
    Integer getInt(String key, Integer defaultValue);
    Boolean getBool(String key, Boolean defaultValue);
}


