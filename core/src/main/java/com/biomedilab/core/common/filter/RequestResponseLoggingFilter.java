package com.biomedilab.core.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Slf4j
@Component
@Order(10)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String ct = request.getContentType();
        boolean isMultipart = ct != null && ct.startsWith("multipart/form-data");
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String fullPath = query == null ? uri : uri + "?" + query;

        if (isMultipart) {
            try {
                filterChain.doFilter(request, response);
            } finally {
                long tookMs = System.currentTimeMillis() - start;
                int status = response.getStatus();
                log.info("{} {} -> {} ({} ms) ct-in={} [multipart elided]",
                    method, fullPath, status, tookMs, nullSafe(ct));
            }
            return;
        }

        ContentCachingRequestWrapper req = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(req, res);
        } finally {
            long tookMs = System.currentTimeMillis() - start;
            int status = res.getStatus();
            String reqBody = safeBody(req.getContentAsByteArray(), req.getContentType());
            String resBody = safeBody(res.getContentAsByteArray(), res.getContentType());
            log.info("{} {} -> {} ({} ms) ct-in={} ct-out={} req={} resp={}",
                method, fullPath, status, tookMs,
                nullSafe(req.getContentType()), nullSafe(res.getContentType()),
                reqBody, resBody);
            res.copyBodyToResponse();
        }
    }

    private String nullSafe(String s) {
        return s == null ? "-" : s;
    }

    private String safeBody(byte[] bytes, String contentType) {
        if (bytes == null || bytes.length == 0) return "-";
        if (contentType != null && contentType.contains("application/json")) {
            String body = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            return truncate(body, 1024);
        }
        return "[" + bytes.length + " bytes]";
    }

    private String truncate(String s, int max) {
        if (s.length() <= max) return s;
        return s.substring(0, max) + "...";
    }
}


