package com.bmi.bot.gateway.common.audit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuditEventPublisher {

	public void publishAudit(String category, String event, String username, String clientIp, String clientDomain, String details) {
		log.info("AUDIT category={} event={} user={} ip={} domain={} details={} ts={}",
			category, event, username, clientIp, clientDomain, details, java.time.Instant.now());
	}

	public void publishSecurityEvent(String type, String username, String clientIp, String clientDomain, String exceptionName) {
		log.info("SECURITY_EVENT type={} user={} ip={} domain={} ex={} ts={}",
			type, username, clientIp, clientDomain, exceptionName, java.time.Instant.now());
	}
} 