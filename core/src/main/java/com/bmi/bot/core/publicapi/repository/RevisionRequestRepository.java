package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.publicapi.entity.RevisionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RevisionRequestRepository extends JpaRepository<RevisionRequest, String> {
    Optional<RevisionRequest> findFirstByApplicationOrderByCreatedAtDesc(CustomerApplication application);
}


