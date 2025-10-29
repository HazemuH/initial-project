package com.bmi.bot.core.master.service.impl;

import com.bmi.bot.core.master.dto.MasterItemRequest;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.entity.MasterAutodebitMode;
import com.bmi.bot.core.master.repository.MasterAutodebitModeRepository;
import com.bmi.bot.core.master.service.MasterAutodebitModeService;
import com.bmi.common.exception.DataNotFoundException;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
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
public class MasterAutodebitModeServiceImpl implements MasterAutodebitModeService {

    private final MasterAutodebitModeRepository repository;
    private final EntitySpecificationBuilder<MasterAutodebitMode> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterAutodebitMode not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        MasterAutodebitMode e = new MasterAutodebitMode();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        MasterAutodebitMode e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterAutodebitMode not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterAutodebitMode not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterAutodebitMode e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterAutodebitMode e) {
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


