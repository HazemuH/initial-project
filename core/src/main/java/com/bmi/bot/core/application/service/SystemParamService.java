package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.SystemParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SystemParamService {
    Page<SystemParam> list(String groupKey, String q, Pageable pageable);
    List<SystemParam> listByGroup(String groupKey);
    Optional<SystemParam> get(String id);
    Optional<SystemParam> getActive(String groupKey, String paramKey);
    SystemParam create(SystemParam param);
    SystemParam update(String id, SystemParam param);
    void delete(String id);
}


