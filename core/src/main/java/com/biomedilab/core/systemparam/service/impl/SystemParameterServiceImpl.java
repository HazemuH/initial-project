package com.biomedilab.core.systemparam.service.impl;

import com.biomedilab.core.systemparam.dto.SystemParamCreateRequest;
import com.biomedilab.core.systemparam.dto.SystemParamResponse;
import com.biomedilab.core.systemparam.dto.SystemParamUpdateRequest;
import com.biomedilab.core.systemparam.entity.SystemParameter;
import com.biomedilab.core.systemparam.repository.SystemParameterRepository;
import com.biomedilab.core.systemparam.service.SystemParameterService;
import com.biomedilab.core.systemparam.specification.SystemParameterSpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SystemParameterServiceImpl implements SystemParameterService {

    private final SystemParameterRepository repository;
    private final SystemParameterSpecificationBuilder spec;

    @Override
    public Page<SystemParamResponse> list(Criteria criteria, Pageable pageable) {
        return repository.findAll(criteria.toSpecification(spec), pageable).map(this::toResponse);
    }

    @Override
    public SystemParamResponse getById(String id) {
        SystemParameter e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        return toResponse(e);
    }

    @Override
    @Transactional
    @CacheEvict(value = "systemParams", allEntries = true)
    public SystemParamResponse create(SystemParamCreateRequest request) {
        if (repository.existsByKey(request.getKey())) {
            throw new IllegalArgumentException("Key already exists");
        }
        SystemParameter e = new SystemParameter();
        e.setKey(request.getKey());
        e.setType(request.getType());
        e.setValue(request.getValue());
        e.setDescription(request.getDescription());
        e.setActive(request.getActive() == null ? Boolean.TRUE : request.getActive());
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    @CacheEvict(value = "systemParams", allEntries = true)
    public SystemParamResponse update(String id, SystemParamUpdateRequest request) {
        SystemParameter e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        if (request.getType() != null) e.setType(request.getType());
        if (request.getValue() != null) e.setValue(request.getValue());
        if (request.getDescription() != null) e.setDescription(request.getDescription());
        if (request.getActive() != null) e.setActive(request.getActive());
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    @CacheEvict(value = "systemParams", allEntries = true)
    public void delete(String id) {
        repository.deleteById(id);
    }

    @Override
    @Cacheable(value = "systemParams", key = "#key")
    public String getString(String key, String defaultValue) {
        return repository.findByKey(key).map(SystemParameter::getValue).orElse(defaultValue);
    }

    @Override
    @Cacheable(value = "systemParams", key = "#key")
    public Integer getInt(String key, Integer defaultValue) {
        return repository.findByKey(key).map(sp -> {
            try { return Integer.valueOf(sp.getValue()); } catch (Exception e) { return defaultValue; }
        }).orElse(defaultValue);
    }

    @Override
    @Cacheable(value = "systemParams", key = "#key")
    public Boolean getBool(String key, Boolean defaultValue) {
        return repository.findByKey(key).map(sp -> {
            try { return Boolean.valueOf(sp.getValue()); } catch (Exception e) { return defaultValue; }
        }).orElse(defaultValue);
    }

    private SystemParamResponse toResponse(SystemParameter e) {
        SystemParamResponse r = new SystemParamResponse();
        r.setId(e.getId());
        r.setKey(e.getKey());
        r.setType(e.getType());
        r.setValue(e.getValue());
        r.setDescription(e.getDescription());
        r.setActive(e.getActive());
        r.setCreatedAt(e.getCreatedAt());
        r.setCreatedBy(e.getCreatedBy());
        r.setUpdatedAt(e.getUpdatedAt());
        r.setUpdatedBy(e.getUpdatedBy());
        return r;
    }
}


