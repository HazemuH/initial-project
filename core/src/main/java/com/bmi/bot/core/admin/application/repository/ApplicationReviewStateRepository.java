package com.bmi.bot.core.admin.application.repository;

import com.bmi.bot.core.admin.application.entity.ApplicationReviewState;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationReviewStateRepository extends JpaRepository<ApplicationReviewState, String> {
    Optional<ApplicationReviewState> findByApplication(CustomerApplication application);
}


