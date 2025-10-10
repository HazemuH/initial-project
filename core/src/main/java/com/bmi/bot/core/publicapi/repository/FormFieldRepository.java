package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.FormField;
import com.bmi.bot.core.publicapi.entity.FormSchema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormFieldRepository extends JpaRepository<FormField, String> {
    List<FormField> findBySchemaOrderByOrderAsc(FormSchema schema);
}


