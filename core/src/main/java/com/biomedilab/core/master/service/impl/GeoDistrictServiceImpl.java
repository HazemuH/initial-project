package com.biomedilab.core.master.service.impl;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.entity.GeoDistrict;
import com.biomedilab.core.master.repository.GeoDistrictRepository;
import com.biomedilab.core.master.service.GeoDistrictService;
import com.biomedilab.core.master.specification.GeoDistrictSpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeoDistrictServiceImpl implements GeoDistrictService {

    private final GeoDistrictRepository repository;
    private final GeoDistrictSpecificationBuilder spec;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        return repository.findAll(criteria.toSpecification(spec), pageable).map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        GeoDistrict e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        return toResponse(e);
    }

    @Override
    public MasterItemResponse create(MasterItemRequest request) {
        GeoDistrict e = new GeoDistrict();
        e.setCode(request.getCode());
        e.setName(request.getName());
        e.setSequence(request.getSequence());
        e.setIsActive(request.getIsActive());
        return toResponse(repository.save(e));
    }

    @Override
    public MasterItemResponse update(String id, MasterItemRequest request) {
        GeoDistrict e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        e.setCode(request.getCode());
        e.setName(request.getName());
        e.setSequence(request.getSequence());
        e.setIsActive(request.getIsActive());
        return toResponse(repository.save(e));
    }

    @Override
    public void delete(String id) {
        repository.deleteById(id);
    }

    private MasterItemResponse toResponse(GeoDistrict e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        r.setCreatedAt(e.getCreatedAt());
        r.setCreatedBy(e.getCreatedBy());
        r.setUpdatedAt(e.getUpdatedAt());
        r.setUpdatedBy(e.getUpdatedBy());
        return r;
    }
}


