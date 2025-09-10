package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.FieldClassification;
import com.bmi.bot.core.application.repository.FieldClassificationRepository;
import com.bmi.bot.core.application.service.FieldClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FieldClassificationServiceImpl implements FieldClassificationService {

    private final FieldClassificationRepository repository;

    @Override
    public Page<FieldClassification> list(String resource, String q, Pageable pageable) {
        Specification<FieldClassification> spec = Specification.where(null);
        if (resource != null && !resource.isBlank()) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("resource"), resource));
        }
        if (q != null && !q.isBlank()) {
            String like = "%" + q.toLowerCase() + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("fieldPath")), like),
                cb.like(cb.lower(root.get("description")), like)
            ));
        }
        return repository.findAll(spec, pageable);
    }

    @Override
    public List<FieldClassification> listActiveByResource(String resource) {
        return repository.findByResourceAndIsActiveTrueOrderByFieldPathAsc(resource);
    }

    @Override
    @Transactional
    public FieldClassification create(FieldClassification model) {
        if (repository.existsByResourceAndFieldPath(model.getResource(), model.getFieldPath())) {
            throw new IllegalArgumentException("Field classification already exists");
        }
        return repository.save(model);
    }

    @Override
    @Transactional
    public FieldClassification update(String id, FieldClassification model) {
        FieldClassification existing = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Field classification not found"));
        existing.setSensitive(model.getSensitive());
        existing.setDescription(model.getDescription());
        if (model.getIsActive() != null) {
            existing.setIsActive(model.getIsActive());
        }
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(String id) {
        repository.deleteById(id);
    }
}


