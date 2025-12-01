package com.example.core.geo.service;

import com.example.core.geo.dto.PostalCodeDto;
import com.example.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostalCodeService {
    Page<PostalCodeDto> list(Criteria criteria, Pageable pageable);
    PostalCodeDto getByCode(String code);
}




