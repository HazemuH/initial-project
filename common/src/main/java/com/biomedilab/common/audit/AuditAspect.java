package com.biomedilab.common.audit;

import com.biomedilab.common.web.wrapper.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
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

	@Value("${AUDIT_EXCHANGE:biomedilab.audit.exchange}")
	private String exchange;
	@Value("${AUDIT_ROUTING_KEY:biomedilab.audit.key}")
	private String routingKey;

	@Around("@annotation(com.biomedilab.common.audit.Audit)")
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
		String menu = audit != null ? audit.menu() : resolveModule(path);
		String beforeJson = serializeArgs(pjp.getArgs());

		try {
			Object result = pjp.proceed();
			log.info("AUDIT_TRIGGER success menu={} action={} user={} method={} path={}", menu, action, username, method, path);
			Object afterObject = extractAfterObject(result);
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
				.device(request.getHeader("User-Agent"))
				.beforeJson(beforeJson)
				.afterJson(toJsonSafe(afterObject))
				.eventType(resolveEventType(method, false))
				.role(resolveRole())
				.module(menu)
				.actionDetails(buildActionDetails(method, path))
				.status("SUCCESS")
				.durationMs(System.currentTimeMillis() - start)
				.build());
			return result;
		} catch (Exception ex) {
			log.info("AUDIT_TRIGGER error menu={} action={} user={} method={} path={} error={}", menu, action, username, method, path, ex.getClass().getSimpleName());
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
				.device(request.getHeader("User-Agent"))
				.beforeJson(beforeJson)
				.eventType(resolveEventType(method, true))
				.role(resolveRole())
				.module(menu)
				.actionDetails(buildActionDetails(method, path))
				.status("ERROR")
				.errorMessage(ex.getClass().getSimpleName() + ": " + ex.getMessage())
				.durationMs(System.currentTimeMillis() - start)
				.build());
			throw ex;
		}
	}

	/**
	 * Extracts the meaningful payload from a controller method return value.
	 * Unwraps ResponseEntity and ApiResponse to capture the actual data object
	 * so audit "after" contains the mutated resource, not the HTTP envelope.
	 */
	private Object extractAfterObject(Object result) {
		if (result == null) {
			return null;
		}
		try {
			// Unwrap ResponseEntity
			if (result instanceof ResponseEntity<?> responseEntity) {
				Object body = responseEntity.getBody();
				return extractAfterObject(body);
			}
			// Unwrap ApiResponse
			if (result instanceof ApiResponse<?> apiResponse) {
				return apiResponse.getData();
			}
			// Otherwise return as-is
			return result;
		} catch (Throwable ignore) {
			return result;
		}
	}

	private String resolveEventType(String httpMethod, boolean isError) {
		if (isError) {
			return "SYSTEM";
		}
		if (httpMethod == null) {
			return "USER_ACCESS";
		}
		return switch (httpMethod.toUpperCase()) {
			case "GET" -> "USER_ACCESS";
			case "POST", "PUT", "PATCH", "DELETE" -> "CHANGES";
			default -> "USER_ACCESS";
		};
	}

	private String resolveModule(String path) {
		if (path == null) return null;
		String[] parts = path.split("/");
		if (parts.length >= 4) {
			return parts[3];
		}
		return parts.length >= 3 ? parts[2] : path;
	}

	private String resolveRole() {
		try {
			var auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth == null || auth.getAuthorities() == null) return null;
			boolean isSuperadmin = auth.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority() != null && a.getAuthority().equalsIgnoreCase("ROLE_SUPERADMIN"));
			return isSuperadmin ? "SUPERADMIN" : "USER";
		} catch (Exception e) {
			return null;
		}
	}

	private String buildActionDetails(String method, String path) {
		return (method != null ? method : "") + " " + (path != null ? path : "");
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
			.filter(arg -> !(arg instanceof HttpServletRequest))
			.filter(arg -> !(arg instanceof HttpServletResponse))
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

