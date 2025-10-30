package com.biomedilab.core.master.service.impl;

import com.biomedilab.core.master.dto.MasterItemRequest;
import com.biomedilab.core.master.dto.MasterItemResponse;
import com.biomedilab.core.master.entity.MasterMaritalStatus;
import com.biomedilab.core.master.repository.MasterMaritalStatusRepository;
import com.biomedilab.core.master.service.MasterMaritalStatusService;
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
public class MasterMaritalStatusServiceImpl implements MasterMaritalStatusService {

    private final MasterMaritalStatusRepository repository;
    private final EntitySpecificationBuilder<MasterMaritalStatus> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        log.info("List MasterMaritalStatus with criteria and pageable");
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        log.info("Get MasterMaritalStatus by id: {}", id);
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterMaritalStatus not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        log.info("Create MasterMaritalStatus code={} name={}", request.getCode(), request.getName());
        MasterMaritalStatus e = new MasterMaritalStatus();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        log.info("Update MasterMaritalStatus id={}", id);
        MasterMaritalStatus e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterMaritalStatus not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Delete MasterMaritalStatus id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterMaritalStatus not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterMaritalStatus e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterMaritalStatus e) {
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


