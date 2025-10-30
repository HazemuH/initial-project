package com.biomedilab.core.master.service;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MasterEmergencyRelationService {
    Page<MasterItemResponse> list(Criteria criteria, Pageable pageable);
    MasterItemResponse getById(String id);
    MasterItemResponse create(MasterItemRequest request);
    MasterItemResponse update(String id, MasterItemRequest request);
    void delete(String id);
}


