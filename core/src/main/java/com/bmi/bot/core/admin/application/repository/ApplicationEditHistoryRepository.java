package com.bmi.bot.core.admin.application.repository;

import com.bmi.bot.core.admin.application.entity.ApplicationEditHistory;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationEditHistoryRepository extends JpaRepository<ApplicationEditHistory, String> {
    List<ApplicationEditHistory> findByApplication(CustomerApplication application);
}


