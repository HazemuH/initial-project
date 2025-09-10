package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.SystemParam;
import com.bmi.bot.core.application.repository.SystemParamRepository;
import com.bmi.bot.core.application.service.SystemParamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SystemParamServiceImpl implements SystemParamService {

    private final SystemParamRepository repository;

    @Override
    public Page<SystemParam> list(String groupKey, String q, Pageable pageable) {
        Specification<SystemParam> spec = Specification.where(null);
        if (groupKey != null && !groupKey.isBlank()) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("groupKey"), groupKey));
        }
        if (q != null && !q.isBlank()) {
            String like = "%" + q.toLowerCase() + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("paramKey")), like),
                cb.like(cb.lower(root.get("paramValue")), like),
                cb.like(cb.lower(root.get("description")), like)
            ));
        }
        return repository.findAll(spec, pageable);
    }

    @Override
    public List<SystemParam> listByGroup(String groupKey) {
        return repository.findByGroupKeyAndIsActiveTrueOrderByParamKeyAsc(groupKey);
    }

    @Override
    public Optional<SystemParam> get(String id) {
        return repository.findById(id);
    }

    @Override
    public Optional<SystemParam> getActive(String groupKey, String paramKey) {
        return repository.findByGroupKeyAndParamKeyAndIsActiveTrue(groupKey, paramKey);
    }

    @Override
    @Transactional
    public SystemParam create(SystemParam param) {
        if (repository.existsByGroupKeyAndParamKey(param.getGroupKey(), param.getParamKey())) {
            throw new IllegalArgumentException("Parameter already exists for group: " + param.getGroupKey());
        }
        return repository.save(param);
    }

    @Override
    @Transactional
    public SystemParam update(String id, SystemParam param) {
        SystemParam existing = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("System parameter not found: " + id));
        existing.setParamValue(param.getParamValue());
        existing.setDescription(param.getDescription());
        if (param.getIsActive() != null) {
            existing.setIsActive(param.getIsActive());
        }
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(String id) {
        repository.deleteById(id);
    }
}


