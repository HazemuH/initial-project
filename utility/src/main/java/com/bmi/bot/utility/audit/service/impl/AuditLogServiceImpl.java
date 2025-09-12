package com.bmi.bot.utility.audit.service.impl;

import com.bmi.bot.utility.audit.AuditLog;
import com.bmi.bot.utility.audit.AuditLogRepository;
import com.bmi.bot.utility.audit.service.AuditLogService;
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

    @Override
    public Page<AuditLog> list(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    public AuditLog getById(String id) {
        return auditLogRepository.findById(id).orElse(null);
    }
}


