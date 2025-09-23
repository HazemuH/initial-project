package com.bmi.bot.core.master.service;

import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.dto.MasterLoanTenorRequest;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MasterLoanTenorService {
    Page<MasterItemResponse> list(Criteria criteria, Pageable pageable);
    MasterItemResponse getById(String id);
    MasterItemResponse create(MasterLoanTenorRequest request);
    MasterItemResponse update(String id, MasterLoanTenorRequest request);
    void delete(String id);
}


