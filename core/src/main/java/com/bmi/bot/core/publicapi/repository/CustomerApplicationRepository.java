package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerApplicationRepository extends JpaRepository<CustomerApplication, String> {
    Optional<CustomerApplication> findByApplicationNo(String applicationNo);
}


