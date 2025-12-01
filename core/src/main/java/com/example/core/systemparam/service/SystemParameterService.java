package com.example.core.systemparam.service;

import com.example.core.systemparam.dto.SystemParamCreateRequest;
import com.example.core.systemparam.dto.SystemParamResponse;
import com.example.core.systemparam.dto.SystemParamUpdateRequest;
import com.example.common.specification.criteria.Criteria;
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


