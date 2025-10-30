package com.biomedilab.core.geo.service;

import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GeoCascadeService {
    Page<MasterItemResponse> provinces(Criteria criteria, Pageable pageable);
    Page<MasterItemResponse> cities(Criteria criteria, Pageable pageable);
    Page<MasterItemResponse> districts(Criteria criteria, Pageable pageable);
    Page<MasterItemResponse> villages(Criteria criteria, Pageable pageable);
}


