package com.bmi.bot.core.admin.application.service;

import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationDetailDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.ApplicationSummaryDto;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.DecisionRequest;
import com.bmi.bot.core.admin.application.dto.AdminApplicationDtos.RevisionRequestDto;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationAdminService {
    Page<ApplicationSummaryDto> list(String categoryCode, Criteria criteria, Pageable pageable);
    ApplicationDetailDto get(String categoryCode, String applicationNo);
    ApplicationDetailDto getById(String categoryCode, String id);
    ApplicationDetailDto update(String categoryCode, String applicationNo, String payloadJson);
    void delete(String categoryCode, String applicationNo);
    ApplicationDetailDto decide(String categoryCode, String applicationNo, DecisionRequest req);
    boolean requestRevision(String categoryCode, String applicationNo, RevisionRequestDto req);
    Page<com.bmi.bot.core.publicapi.entity.ApplicationTimeline> timeline(String categoryCode, String applicationNo, Pageable pageable);
}


