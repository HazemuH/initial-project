package com.biomedilab.core.master.service.impl;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.entity.MasterEducation;
import com.biomedilab.core.master.repository.MasterEducationRepository;
import com.biomedilab.core.master.service.MasterEducationService;
import com.biomedilab.common.exception.DataNotFoundException;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MasterEducationServiceImpl implements MasterEducationService {

    private final MasterEducationRepository repository;
    private final EntitySpecificationBuilder<MasterEducation> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterEducation not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        MasterEducation e = new MasterEducation();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        MasterEducation e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterEducation not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterEducation not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterEducation e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterEducation e) {
        MasterItemResponse resp = new MasterItemResponse();
        resp.setId(e.getId());
        resp.setCode(e.getCode());
        resp.setName(e.getName());
        resp.setSequence(e.getSequence());
        resp.setIsActive(e.getIsActive());
        resp.setCreatedAt(e.getCreatedAt());
        resp.setCreatedBy(e.getCreatedBy());
        resp.setUpdatedAt(e.getUpdatedAt());
        resp.setUpdatedBy(e.getUpdatedBy());
        return resp;
    }
}


