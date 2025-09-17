package com.bmi.bot.core.whistle.service;

import com.bmi.bot.core.whistle.dto.WhistleReportPublicRequest;
import com.bmi.bot.core.whistle.dto.WhistleReportResponse;
import com.bmi.bot.core.whistle.dto.WhistleStatusHistoryResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WhistleService {
    // Public submit
    WhistleReportResponse submit(WhistleReportPublicRequest request, String remoteIp);
    // Admin list/view
    Page<WhistleReportResponse> list(Criteria criteria, Pageable pageable);
    WhistleReportResponse getById(String id);
    Page<WhistleStatusHistoryResponse> listHistory(String id, Pageable pageable);
    // Admin actions
    WhistleReportResponse start(String id, String note);
    WhistleReportResponse solve(String id, String note);
    WhistleReportResponse reject(String id, String reason);
}
