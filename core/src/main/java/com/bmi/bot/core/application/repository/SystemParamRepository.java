package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.SystemParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SystemParamRepository extends JpaRepository<SystemParam, String>, JpaSpecificationExecutor<SystemParam> {
    Optional<SystemParam> findByGroupKeyAndParamKeyAndIsActiveTrue(String groupKey, String paramKey);
    List<SystemParam> findByGroupKeyAndIsActiveTrueOrderByParamKeyAsc(String groupKey);
    boolean existsByGroupKeyAndParamKey(String groupKey, String paramKey);
}


