package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.FormSchema;
import com.bmi.bot.core.publicapi.entity.FormStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormStepRepository extends JpaRepository<FormStep, String> {
    List<FormStep> findBySchemaOrderByOrderAsc(FormSchema schema);
}


