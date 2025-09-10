package com.bmi.common.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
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

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

	private final RabbitTemplate rabbitTemplate;
	private final HttpServletRequest request;
	private final ObjectMapper objectMapper;

	@Value("${AUDIT_EXCHANGE:bot.audit.exchange}")
	private String exchange;
	@Value("${AUDIT_ROUTING_KEY:bot.audit.key}")
	private String routingKey;

	@Around("@annotation(com.bmi.common.audit.Audit)")
	public Object aroundController(ProceedingJoinPoint pjp) throws Throwable {
		long start = System.currentTimeMillis();
		String username = SecurityContextHolder.getContext().getAuthentication() != null
			? SecurityContextHolder.getContext().getAuthentication().getName() : "anonymous";
		String path = request.getRequestURI();
		String method = request.getMethod();
		String clientIp = request.getRemoteAddr();
		MethodSignature sig = (MethodSignature) pjp.getSignature();
		Audit audit = sig.getMethod().getAnnotation(Audit.class);
		String action = audit != null ? audit.action() : sig.getDeclaringType().getSimpleName() + "." + sig.getMethod().getName();
		String beforeJson = serializeArgs(pjp.getArgs());

		try {
			Object result = pjp.proceed();
			publish(AuditMessage.builder()
				.id(UUID.randomUUID().toString())
				.occurredAt(OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
				.username(username)
				.action(action)
				.resource(path)
				.correlationId(request.getHeader("X-Correlation-ID"))
				.httpMethod(method)
				.path(path)
				.clientIp(clientIp)
				.beforeJson(beforeJson)
				.afterJson(toJsonSafe(result))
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
				.resource(path)
				.correlationId(request.getHeader("X-Correlation-ID"))
				.httpMethod(method)
				.path(path)
				.clientIp(clientIp)
				.beforeJson(beforeJson)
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

	private String serializeArgs(Object[] args) {
		if (args == null || args.length == 0) {
			return null;
		}
		Object[] filtered = Arrays.stream(args)
			.filter(arg -> arg != null)
			.filter(arg -> !(arg instanceof jakarta.servlet.http.HttpServletRequest))
			.filter(arg -> !(arg instanceof jakarta.servlet.http.HttpServletResponse))
			.toArray();
		if (filtered.length == 0) {
			return null;
		}
		Object toSerialize = filtered.length == 1 ? sanitizeForLogging(filtered[0]) : Arrays.stream(filtered)
			.map(this::sanitizeForLogging)
			.toArray();
		return toJsonSafe(toSerialize);
	}

	private Object sanitizeForLogging(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof CharSequence || value.getClass().isPrimitive()) {
			return value;
		}
		if (value instanceof Collection<?>) {
			return ((Collection<?>) value).stream().map(this::sanitizeForLogging).toList();
		}
		if (value.getClass().isArray()) {
			Object[] array = (Object[]) value;
			return Arrays.stream(array).map(this::sanitizeForLogging).toArray();
		}
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> map = objectMapper.convertValue(value, Map.class);
			return redactSensitive(map);
		} catch (IllegalArgumentException e) {
			return String.valueOf(value);
		}
	}

	private Map<String, Object> redactSensitive(Map<String, Object> input) {
		if (input == null) {
			return null;
		}
		Map<String, Object> result = new HashMap<>();
		for (Map.Entry<String, Object> entry : input.entrySet()) {
			String key = entry.getKey();
			Object val = entry.getValue();
			if (isSensitiveKey(key)) {
				result.put(key, maskValue(val));
			} else if (val instanceof Map<?, ?> m) {
				@SuppressWarnings("unchecked")
				Map<String, Object> mapVal = (Map<String, Object>) m;
				result.put(key, redactSensitive(mapVal));
			} else if (val instanceof Collection<?> c) {
				result.put(key, c.stream().map(this::sanitizeForLogging).toList());
			} else if (val != null && val.getClass().isArray()) {
				Object[] arr = (Object[]) val;
				result.put(key, Arrays.stream(arr).map(this::sanitizeForLogging).toArray());
			} else {
				result.put(key, val);
			}
		}
		return result;
	}

	private boolean isSensitiveKey(String key) {
		if (key == null) {
			return false;
		}
		String k = key.toLowerCase();
		Set<String> exact = Set.of("password", "newpassword", "oldpassword", "token", "refreshtoken", "accesstoken", "authorization", "clientsecret", "secret", "otp");
		if (exact.contains(k)) {
			return true;
		}
		return k.contains("password") || k.contains("token") || k.contains("secret");
	}

	private Object maskValue(Object val) {
		if (val == null) {
			return null;
		}
		String s = String.valueOf(val);
		int keep = Math.min(2, s.length());
		return s.substring(0, keep) + "***";
	}

	private String toJsonSafe(Object obj) {
		if (obj == null) {
			return null;
		}
		try {
			Object sanitized = sanitizeForLogging(obj);
			return objectMapper.writeValueAsString(sanitized);
		} catch (JsonProcessingException e) {
			return String.valueOf(obj);
		}
	}
}

