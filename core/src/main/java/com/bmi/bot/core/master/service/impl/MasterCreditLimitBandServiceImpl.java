package com.bmi.bot.core.master.service.impl;

import com.bmi.bot.core.master.dto.MasterItemRequest;
import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.entity.MasterCreditLimitBand;
import com.bmi.bot.core.master.repository.MasterCreditLimitBandRepository;
import com.bmi.bot.core.master.service.MasterCreditLimitBandService;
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
public class MasterCreditLimitBandServiceImpl implements MasterCreditLimitBandService {

    private final MasterCreditLimitBandRepository repository;
    private final EntitySpecificationBuilder<MasterCreditLimitBand> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        log.info("List MasterCreditLimitBand with criteria and pageable");
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        log.info("Get MasterCreditLimitBand by id: {}", id);
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterCreditLimitBand not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterItemRequest request) {
        log.info("Create MasterCreditLimitBand code={} name={}", request.getCode(), request.getName());
        MasterCreditLimitBand e = new MasterCreditLimitBand();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterItemRequest request) {
        log.info("Update MasterCreditLimitBand id={}", id);
        MasterCreditLimitBand e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterCreditLimitBand not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Delete MasterCreditLimitBand id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterCreditLimitBand not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterCreditLimitBand e, MasterItemRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
    }

    private MasterItemResponse toResponse(MasterCreditLimitBand e) {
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


