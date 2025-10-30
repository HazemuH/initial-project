package com.biomedilab.gateway.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

	public static final String HEADER_REQUEST_ID = "X-Request-ID";
	public static final String HEADER_CORRELATION_ID = "X-Correlation-ID";
	public static final String MDC_REQUEST_ID = "requestId";
	public static final String MDC_CORRELATION_ID = "correlationId";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String requestId = getOrCreate(request, HEADER_REQUEST_ID);
		String correlationId = getOrCreate(request, HEADER_CORRELATION_ID);

		MDC.put(MDC_REQUEST_ID, requestId);
		MDC.put(MDC_CORRELATION_ID, correlationId);
		response.setHeader(HEADER_REQUEST_ID, requestId);
		response.setHeader(HEADER_CORRELATION_ID, correlationId);
		try {
			filterChain.doFilter(request, response);
		} finally {
			MDC.remove(MDC_REQUEST_ID);
			MDC.remove(MDC_CORRELATION_ID);
		}
	}

	private String getOrCreate(HttpServletRequest request, String header) {
		String value = request.getHeader(header);
		if (value == null || value.isBlank()) {
			value = UUID.randomUUID().toString();
		}
		return value;
	}
} 