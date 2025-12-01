package com.example.core.geo.service.impl;

import com.example.core.geo.dto.PostalCodeDto;
import com.example.core.geo.service.PostalCodeService;
import com.example.core.master.entity.GeoZip;
import com.example.core.master.repository.GeoZipRepository;
import com.example.core.master.specification.GeoZipSpecificationBuilder;
import com.example.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostalCodeServiceImpl implements PostalCodeService {

    private final GeoZipRepository repository;
    private final GeoZipSpecificationBuilder specificationBuilder;

    @Override
    public Page<PostalCodeDto> list(Criteria criteria, Pageable pageable) {
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toDto);
    }

    @Override
    public PostalCodeDto getByCode(String code) {
        return repository.findByCode(code).map(this::toDto).orElse(null);
    }

    private PostalCodeDto toDto(GeoZip e) {
        PostalCodeDto d = new PostalCodeDto();
        d.setCode(e.getCode());
        d.setAreaName(e.getName());
        d.setCovered(e.getCovered());
        return d;
    }
}


