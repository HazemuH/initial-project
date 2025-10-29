package com.bmi.bot.core.master.service.impl;

import com.bmi.bot.core.master.dto.MasterItemResponse;
import com.bmi.bot.core.master.dto.MasterLoanTenorRequest;
import com.bmi.bot.core.master.entity.MasterLoanTenor;
import com.bmi.bot.core.master.repository.MasterLoanTenorRepository;
import com.bmi.bot.core.master.service.MasterLoanTenorService;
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
public class MasterLoanTenorServiceImpl implements MasterLoanTenorService {

    private final MasterLoanTenorRepository repository;
    private final EntitySpecificationBuilder<MasterLoanTenor> specificationBuilder;

    @Override
    public Page<MasterItemResponse> list(Criteria criteria, Pageable pageable) {
        log.info("List MasterLoanTenor with criteria and pageable");
        return repository.findAll(criteria.toSpecification(specificationBuilder), pageable)
                .map(this::toResponse);
    }

    @Override
    public MasterItemResponse getById(String id) {
        log.info("Get MasterLoanTenor by id: {}", id);
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new DataNotFoundException("MasterLoanTenor not found"));
    }

    @Override
    @Transactional
    public MasterItemResponse create(MasterLoanTenorRequest request) {
        log.info("Create MasterLoanTenor code={} name={}", request.getCode(), request.getName());
        MasterLoanTenor e = new MasterLoanTenor();
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public MasterItemResponse update(String id, MasterLoanTenorRequest request) {
        log.info("Update MasterLoanTenor id={}", id);
        MasterLoanTenor e = repository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("MasterLoanTenor not found"));
        apply(e, request);
        return toResponse(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Delete MasterLoanTenor id={}", id);
        if (!repository.existsById(id)) {
            throw new DataNotFoundException("MasterLoanTenor not found");
        }
        repository.deleteById(id);
    }

    private void apply(MasterLoanTenor e, MasterLoanTenorRequest r) {
        e.setCode(r.getCode());
        e.setName(r.getName());
        e.setSequence(r.getSequence());
        e.setIsActive(r.getIsActive());
        e.setMonths(r.getMonths());
    }

    private MasterItemResponse toResponse(MasterLoanTenor e) {
        MasterItemResponse r = new MasterItemResponse();
        r.setId(e.getId());
        r.setCode(e.getCode());
        r.setName(e.getName());
        r.setSequence(e.getSequence());
        r.setIsActive(e.getIsActive());
        r.setMonths(e.getMonths());
        r.setCreatedAt(e.getCreatedAt());
        r.setCreatedBy(e.getCreatedBy());
        r.setUpdatedAt(e.getUpdatedAt());
        r.setUpdatedBy(e.getUpdatedBy());
        return r;
    }
}


