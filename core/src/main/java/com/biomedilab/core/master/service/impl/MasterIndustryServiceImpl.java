package com.biomedilab.core.master.service.impl;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.entity.MasterIndustry;
import com.biomedilab.core.master.repository.MasterIndustryRepository;
import com.biomedilab.core.master.service.MasterIndustryService;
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
public class MasterIndustryServiceImpl implements MasterIndustryService {

    private final MasterIndustryRepository repository;
    private final EntitySpecificationBuilder<MasterIndustry> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        log.info("List MasterIndustry with criteria and pageable");
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        log.info("Get MasterIndustry by id: {}", id);
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterIndustry not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        log.info("Create MasterIndustry code={} name={}", request.getCode(), request.getName());
        MasterIndustry e = new MasterIndustry();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        log.info("Update MasterIndustry id={}", id);
        MasterIndustry e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterIndustry not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Delete MasterIndustry id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterIndustry not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterIndustry e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterIndustry e) {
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


