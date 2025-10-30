package com.biomedilab.utility.audit;

import com.biomedilab.common.audit.AuditMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditMessageListener {

	private final AuditLogRepository auditLogRepository;

	@RabbitListener(queues = "${AUDIT_QUEUE:biomedilab.audit.queue}")
	public void onMessage(AuditMessage msg) {
		try {
			log.info("AUDIT_CONSUME received id={} user={} action={} module={} status={}", msg.getId(), msg.getUsername(), msg.getAction(), msg.getModule(), msg.getStatus());
			AuditLog logEntity = new AuditLog();
			logEntity.setId(msg.getId());
			logEntity.setOccurredAt(OffsetDateTime.parse(msg.getOccurredAt(), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
			logEntity.setUsername(msg.getUsername());
			logEntity.setAction(msg.getAction());
			logEntity.setResource(msg.getResource());
			logEntity.setCorrelationId(msg.getCorrelationId());
			logEntity.setHttpMethod(msg.getHttpMethod());
			logEntity.setPath(msg.getPath());
			logEntity.setClientIp(msg.getClientIp());
			logEntity.setDevice(msg.getDevice());
			logEntity.setBeforeJson(msg.getBeforeJson());
			logEntity.setAfterJson(msg.getAfterJson());
			logEntity.setEventType(msg.getEventType());
			logEntity.setRole(msg.getRole());
			logEntity.setModule(msg.getModule());
			logEntity.setActionDetails(msg.getActionDetails());
			logEntity.setStatus("SUCCESS".equalsIgnoreCase(msg.getStatus()) ? AuditLog.Status.SUCCESS : AuditLog.Status.ERROR);
			logEntity.setErrorMessage(msg.getErrorMessage());
			logEntity.setDurationMs(msg.getDurationMs());
			auditLogRepository.save(logEntity);
			log.info("AUDIT_PERSIST saved id={} status={}", logEntity.getId(), logEntity.getStatus());
		} catch (Exception e) {
			log.error("AUDIT_PERSIST_FAILED id={} error={}", msg != null ? msg.getId() : null, e.getMessage(), e);
		}
	}
} 