package com.bmi.bot.core.referral.service;

import com.bmi.bot.core.referral.dto.ReferralRequest;
import com.bmi.bot.core.referral.dto.ReferralResponse;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReferralService {
    Page<ReferralResponse> list(Criteria criteria, Pageable pageable);
    ReferralResponse getById(String id);
    ReferralResponse create(ReferralRequest request);
    ReferralResponse update(String id, ReferralRequest request);
    void delete(String id);
    String generateCode(String prefix, int length);
}
