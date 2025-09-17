package com.bmi.bot.core.whistle.repository;

import com.bmi.bot.core.whistle.entity.WhistleReportStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WhistleReportStatusHistoryRepository extends JpaRepository<WhistleReportStatusHistory, String> {
    List<WhistleReportStatusHistory> findByReportIdOrderByCreatedAtAsc(String reportId);
    Page<WhistleReportStatusHistory> findByReportId(String reportId, Pageable pageable);
}


