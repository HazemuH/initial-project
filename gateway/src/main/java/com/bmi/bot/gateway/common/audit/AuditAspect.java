package com.bmi.bot.gateway.common.audit;

import com.bmi.common.audit.AuditMessage;
import com.bmi.bot.gateway.common.web.CorrelationIdFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

	private final RabbitTemplate rabbitTemplate;
	private final HttpServletRequest request;

	@Value("${AUDIT_EXCHANGE:bot.audit.exchange}")
	private String exchange;
	@Value("${AUDIT_ROUTING_KEY:bot.audit.key}")
	private String routingKey;

	@Around("within(@org.springframework.web.bind.annotation.RestController *) && execution(* com.bmi.bot.gateway..controller..*(..))")
	public Object aroundController(ProceedingJoinPoint pjp) throws Throwable {
		long start = System.currentTimeMillis();
		String correlationId = request.getHeader(CorrelationIdFilter.HEADER_CORRELATION_ID);
		String username = SecurityContextHolder.getContext().getAuthentication() != null
			? SecurityContextHolder.getContext().getAuthentication().getName() : "anonymous";
		String path = request.getRequestURI();
		String method = request.getMethod();
		String clientIp = request.getRemoteAddr();
		MethodSignature sig = (MethodSignature) pjp.getSignature();
		String action = sig.getDeclaringType().getSimpleName() + "." + sig.getMethod().getName();
		String resource = path;

		try {
			Object result = pjp.proceed();
			publish(AuditMessage.builder()
				.id(UUID.randomUUID().toString())
				.occurredAt(OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
				.username(username)
				.action(action)
				.resource(resource)
				.correlationId(correlationId)
				.httpMethod(method)
				.path(path)
				.clientIp(clientIp)
				.status("SUCCESS")
				.durationMs(System.currentTimeMillis() - start)
				.build());
			return result;
		} catch (Exception ex) {
			publish(AuditMessage.builder()
				.id(UUID.randomUUID().toString())
				.occurredAt(OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
				.username(username)
				.action(action)
				.resource(resource)
				.correlationId(correlationId)
				.httpMethod(method)
				.path(path)
				.clientIp(clientIp)
				.status("ERROR")
				.errorMessage(ex.getClass().getSimpleName() + ": " + ex.getMessage())
				.durationMs(System.currentTimeMillis() - start)
				.build());
			throw ex;
		}
	}

	private void publish(AuditMessage message) {
		try {
			rabbitTemplate.convertAndSend(exchange, routingKey, message);
		} catch (Exception e) {
			log.error("Failed to publish audit message: {}", message, e);
		}
	}
} 