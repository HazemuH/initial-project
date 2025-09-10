package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.FieldClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface FieldClassificationRepository extends JpaRepository<FieldClassification, String>, JpaSpecificationExecutor<FieldClassification> {
    List<FieldClassification> findByResourceAndIsActiveTrueOrderByFieldPathAsc(String resource);
    boolean existsByResourceAndFieldPath(String resource, String fieldPath);
}


