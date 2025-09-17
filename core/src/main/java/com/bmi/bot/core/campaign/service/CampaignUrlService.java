package com.bmi.bot.core.campaign.service;

import com.bmi.bot.core.campaign.dto.CampaignUrlRequest;
import com.bmi.bot.core.campaign.dto.CampaignUrlResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CampaignUrlService {
    Page<CampaignUrlResponse> list(Criteria criteria, Pageable pageable);
    CampaignUrlResponse getById(String id);
    CampaignUrlResponse create(CampaignUrlRequest request);
    CampaignUrlResponse update(String id, CampaignUrlRequest request);
    void delete(String id);
}
