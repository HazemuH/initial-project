package com.biomedilab.utility.audit.service.impl;

import com.biomedilab.utility.audit.AuditLog;
import com.biomedilab.utility.audit.AuditLogRepository;
import com.biomedilab.utility.audit.service.AuditLogService;
import com.biomedilab.utility.audit.specification.AuditLogSpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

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

    @Override
    public byte[] exportCsv(Criteria criteria) {
        StringBuilder sb = new StringBuilder();
        // Write UTF-8 BOM for Excel compatibility
        final String bom = "\uFEFF";
        sb.append(bom);
        // header
        sb.append("id,occurredAt,username,action,resource,correlationId,httpMethod,path,clientIp,device,eventType,role,module,status,errorMessage,durationMs").append('\n');
        auditLogRepository.findAll(criteria == null || criteria.isEmpty() ? null : criteria.toSpecification(auditLogSpecificationBuilder))
            .forEach(log -> sb.append(toCsvRow(log)).append('\n'));
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\n") || value.contains("\r") || value.contains("\"");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? '"' + escaped + '"' : escaped;
    }

    private String toCsvRow(AuditLog log) {
        StringBuilder row = new StringBuilder();
        row.append(escapeCsv(log.getId())).append(',')
            .append(escapeCsv(log.getOccurredAt() != null ? log.getOccurredAt().toString() : ""))
            .append(',').append(escapeCsv(log.getUsername()))
            .append(',').append(escapeCsv(log.getAction()))
            .append(',').append(escapeCsv(log.getResource()))
            .append(',').append(escapeCsv(log.getCorrelationId()))
            .append(',').append(escapeCsv(log.getHttpMethod()))
            .append(',').append(escapeCsv(log.getPath()))
            .append(',').append(escapeCsv(log.getClientIp()))
            .append(',').append(escapeCsv(log.getDevice()))
            .append(',').append(escapeCsv(log.getEventType()))
            .append(',').append(escapeCsv(log.getRole()))
            .append(',').append(escapeCsv(log.getModule()))
            .append(',').append(escapeCsv(log.getStatus() != null ? log.getStatus().name() : ""))
            .append(',').append(escapeCsv(log.getErrorMessage()))
            .append(',').append(log.getDurationMs() != null ? String.valueOf(log.getDurationMs()) : "");
        return row.toString();
    }
}


