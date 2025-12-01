package com.example.core.master.service.impl;

import com.example.core.master.dto.MasterItemRequest;
import com.example.core.master.dto.MasterItemResponse;
import com.example.core.master.entity.MasterBank;
import com.example.core.master.repository.MasterBankRepository;
import com.example.core.master.service.MasterBankService;
import com.example.common.exception.DataNotFoundException;
import com.example.common.specification.builder.EntitySpecificationBuilder;
import com.example.common.specification.criteria.Criteria;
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
public class MasterBankServiceImpl implements MasterBankService {

    private final MasterBankRepository repository;
    private final EntitySpecificationBuilder<MasterBank> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        log.info("List MasterBank with criteria and pageable");
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        log.info("Get MasterBank by id: {}", id);
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterBank not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        log.info("Create MasterBank code={} name={}", request.getCode(), request.getName());
        MasterBank e = new MasterBank();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        log.info("Update MasterBank id={}", id);
        MasterBank e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterBank not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Delete MasterBank id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterBank not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterBank e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterBank e) {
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


