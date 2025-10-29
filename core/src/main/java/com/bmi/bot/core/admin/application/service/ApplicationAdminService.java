package com.bmi.bot.core.admin.application.service;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.AdminEditsRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionOutcomeDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.RevisionRequestDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.SaveReviewRequest;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationAdminService {
    Page<ApplicationSummaryDto> list(String categoryCode, Criteria criteria, Pageable pageable);
    ApplicationDetailDto get(String categoryCode, String applicationNo);
    ApplicationDetailDto getById(String categoryCode, String id);
    ApplicationDetailDto update(String categoryCode, String applicationNo, String payloadJson);
    void delete(String categoryCode, String applicationNo);
    DecisionOutcomeDto decide(String categoryCode, String applicationNo, DecisionRequest req);
    boolean requestRevision(String categoryCode, String applicationNo, RevisionRequestDto req);
    Page<com.bmi.bot.core.publicapi.entity.ApplicationTimeline> timeline(String categoryCode, String applicationNo, Pageable pageable);

    // New
    void saveReview(String categoryCode, String applicationNo, SaveReviewRequest request, String actor);
    boolean submitRevisionFromReview(String categoryCode, String applicationNo, String actor);
    void applyEdits(String categoryCode, String applicationNo, AdminEditsRequest request, String actor);
    void handoff(String categoryCode, String applicationNo, String actor);

    /**
     * Export application summaries as CSV bytes for the given category and filter criteria.
     */
    byte[] exportCsv(String categoryCode, Criteria criteria);
}


