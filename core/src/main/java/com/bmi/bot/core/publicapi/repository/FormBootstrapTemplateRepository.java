package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.FormBootstrapTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FormBootstrapTemplateRepository extends JpaRepository<FormBootstrapTemplate, String> {
    Optional<FormBootstrapTemplate> findFirstByCategoryCodeAndActiveIsTrueOrderByUpdatedAtDesc(String categoryCode);
    Optional<FormBootstrapTemplate> findFirstByCategoryCodeAndVersion(String categoryCode, String version);
}


