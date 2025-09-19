package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.ApplicationTimeline;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationTimelineRepository extends JpaRepository<ApplicationTimeline, String> {
    List<ApplicationTimeline> findByApplicationOrderByCheckedAtAsc(CustomerApplication application);
}


