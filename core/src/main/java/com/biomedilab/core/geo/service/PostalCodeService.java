package com.biomedilab.core.geo.service;

import com.biomedilab.core.geo.dto.PostalCodeDto;
import com.biomedilab.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostalCodeService {
    Page<PostalCodeDto> list(Criteria criteria, Pageable pageable);
    PostalCodeDto getByCode(String code);
}




