package com.example.core.geo.service.impl;

import com.example.core.geo.service.GeoCascadeService;
import com.example.core.master.dto.MasterItemResponse;
import com.example.core.master.entity.GeoCity;
import com.example.core.master.entity.GeoDistrict;
import com.example.core.master.entity.GeoProvince;
import com.example.core.master.entity.GeoVillage;
import com.example.core.master.repository.GeoCityRepository;
import com.example.core.master.repository.GeoDistrictRepository;
import com.example.core.master.repository.GeoProvinceRepository;
import com.example.core.master.repository.GeoVillageRepository;
import com.example.core.master.specification.GeoCitySpecificationBuilder;
import com.example.core.master.specification.GeoDistrictSpecificationBuilder;
import com.example.core.master.specification.GeoProvinceSpecificationBuilder;
import com.example.core.master.specification.GeoVillageSpecificationBuilder;
import com.example.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeoCascadeServiceImpl implements GeoCascadeService {

    private final GeoProvinceRepository provinceRepository;
    private final GeoCityRepository cityRepository;
    private final GeoDistrictRepository districtRepository;
    private final GeoVillageRepository villageRepository;
    private final GeoProvinceSpecificationBuilder provinceSpec;
    private final GeoCitySpecificationBuilder citySpec;
    private final GeoDistrictSpecificationBuilder districtSpec;
    private final GeoVillageSpecificationBuilder villageSpec;

    @Override
    public Page<MasterItemResponse> provinces(Criteria criteria, Pageable pageable) {
        return provinceRepository.findAll(criteria.toSpecification(provinceSpec), pageable)
                .map(this::toResponse);
    }

    @Override
    public Page<MasterItemResponse> cities(Criteria criteria, Pageable pageable) {
        return cityRepository.findAll(criteria.toSpecification(citySpec), pageable)
                .map(this::toResponse);
    }

    @Override
    public Page<MasterItemResponse> districts(Criteria criteria, Pageable pageable) {
        return districtRepository.findAll(criteria.toSpecification(districtSpec), pageable)
                .map(this::toResponse);
    }

    @Override
    public Page<MasterItemResponse> villages(Criteria criteria, Pageable pageable) {
        return villageRepository.findAll(criteria.toSpecification(villageSpec), pageable)
                .map(this::toResponse);
    }

    private MasterItemResponse toResponse(GeoProvince e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        return r;
    }

    private MasterItemResponse toResponse(GeoCity e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        return r;
    }

    private MasterItemResponse toResponse(GeoDistrict e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        return r;
    }

    private MasterItemResponse toResponse(GeoVillage e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        return r;
    }
}


