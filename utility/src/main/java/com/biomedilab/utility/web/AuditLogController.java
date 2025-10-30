package com.biomedilab.utility.web;

import com.biomedilab.utility.audit.AuditLog;
import com.biomedilab.utility.audit.service.AuditLogService;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit/logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "View and export audit logs (utility)")
public class AuditLogController {

	private final ResponseService responseService;
	private final AuditLogService auditLogService;

	@GetMapping
	@Operation(summary = "List audit logs")
	@PreAuthorize("hasPermission('AUDIT','VIEW')")
	public ResponseEntity<ApiResponse<Page<AuditLog>>> list(@CriteriaParam Criteria criteria, Pageable pageable) {
		Page<AuditLog> page = auditLogService.list(criteria, pageable);
		return responseService.toResponse(responseService.success(page));
	}

	@GetMapping(value = "/export", produces = "text/csv")
	@Operation(summary = "Download audit logs as CSV")
	@PreAuthorize("hasPermission('AUDIT','EXPORT')")
	public ResponseEntity<byte[]> exportCsv(@CriteriaParam Criteria criteria) {
		byte[] csv = auditLogService.exportCsv(criteria);
		HttpHeaders headers = new HttpHeaders();
		String filename = "audit-logs-" + java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC).toString().replace(":", "").replace("-", "").replace(".", "").replace("Z", "Z") + ".csv";
		headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
		headers.set(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8");
		return ResponseEntity.ok().headers(headers).body(csv);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get audit log by id")
	@PreAuthorize("hasPermission('AUDIT','VIEW')")
	public ResponseEntity<ApiResponse<AuditLog>> get(@PathVariable String id) {
		AuditLog log = auditLogService.getById(id);
		return responseService.toResponse(responseService.success(log));
	}
}
