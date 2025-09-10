package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.FieldClassification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FieldClassificationService {
    Page<FieldClassification> list(String resource, String q, Pageable pageable);
    List<FieldClassification> listActiveByResource(String resource);
    FieldClassification create(FieldClassification model);
    FieldClassification update(String id, FieldClassification model);
    void delete(String id);
}


