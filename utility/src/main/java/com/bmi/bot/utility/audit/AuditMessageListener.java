package com.bmi.bot.utility.audit;

import com.bmi.common.audit.AuditMessage;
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

	@RabbitListener(queues = "${AUDIT_QUEUE:bot.audit.queue}")
	public void onMessage(AuditMessage msg) {
		try {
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
			logEntity.setBeforeJson(msg.getBeforeJson());
			logEntity.setAfterJson(msg.getAfterJson());
			logEntity.setStatus("SUCCESS".equalsIgnoreCase(msg.getStatus()) ? AuditLog.Status.SUCCESS : AuditLog.Status.ERROR);
			logEntity.setErrorMessage(msg.getErrorMessage());
			logEntity.setDurationMs(msg.getDurationMs());
			auditLogRepository.save(logEntity);
		} catch (Exception e) {
			log.error("Failed to persist audit message: {}", msg, e);
		}
	}
} 