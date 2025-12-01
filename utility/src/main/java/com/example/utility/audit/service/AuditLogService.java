package com.example.utility.audit.service;

import com.example.utility.audit.AuditLog;
import com.example.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    Page<AuditLog> list(Pageable pageable);
    Page<AuditLog> list(Criteria criteria, Pageable pageable);
    AuditLog getById(String id);

    /**
     * Export audit logs that match the given criteria as CSV bytes.
     */
    byte[] exportCsv(Criteria criteria);
}


