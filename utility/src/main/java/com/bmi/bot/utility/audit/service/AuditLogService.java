package com.bmi.bot.utility.audit.service;

import com.bmi.bot.utility.audit.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    Page<AuditLog> list(Pageable pageable);
    AuditLog getById(String id);
}


