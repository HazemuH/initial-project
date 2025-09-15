package com.bmi.bot.core.whistle.service;

import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WhistleService {
    // Public submit
    WhistleReportResponse submit(WhistleReportPublicRequest request, String remoteIp);
    // Admin list/view/update status
    Page<WhistleReportResponse> list(Criteria criteria, Pageable pageable);
    WhistleReportResponse getById(String id);
    WhistleReportResponse updateStatus(String id, String status);
}
