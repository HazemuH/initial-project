package com.bmi.bot.utility.audit.service.impl;

import com.bmi.bot.utility.audit.AuditLog;
import com.bmi.bot.utility.audit.AuditLogRepository;
import com.bmi.bot.utility.audit.service.AuditLogService;
import com.bmi.bot.utility.audit.specification.AuditLogSpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditLogSpecificationBuilder auditLogSpecificationBuilder;

    @Override
    public Page<AuditLog> list(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    public Page<AuditLog> list(Criteria criteria, Pageable pageable) {
        if (criteria == null || criteria.isEmpty()) {
            return auditLogRepository.findAll(pageable);
        }
        return auditLogRepository.findAll(criteria.toSpecification(auditLogSpecificationBuilder), pageable);
    }
    
    @Override
    public AuditLog getById(String id) {
        return auditLogRepository.findById(id).orElse(null);
    }
}


