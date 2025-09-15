package com.bmi.bot.core.whistle.repository;

import com.bmi.bot.core.whistle.entity.WhistleReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhistleReportRepository extends JpaRepository<WhistleReport, String>, JpaSpecificationExecutor<WhistleReport> {
    Optional<WhistleReport> findByTicketNo(String ticketNo);
}
