package com.biomedilab.utility.audit.service;

import com.biomedilab.utility.audit.AuditLog;
import com.biomedilab.common.specification.criteria.Criteria;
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


