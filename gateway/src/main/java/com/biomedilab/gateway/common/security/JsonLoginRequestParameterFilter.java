package com.biomedilab.gateway.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class JsonLoginRequestParameterFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    public JsonLoginRequestParameterFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        if (isLogin(request) && isJson(request) && missingCredentials(request)) {
            Map<String, String> creds = parseCredentials(request);
            HttpServletRequest wrapped = new UsernamePasswordRequestWrapper(request, creds);
            filterChain.doFilter(wrapped, response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean isLogin(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod()) && request.getRequestURI() != null
            && request.getRequestURI().endsWith("/api/v1/auth/login");
    }

    private boolean isJson(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }

    private boolean missingCredentials(HttpServletRequest request) {
        return request.getParameter("username") == null || request.getParameter("password") == null;
    }

    private Map<String, String> parseCredentials(HttpServletRequest request) {
        try {
            Map<?, ?> body = objectMapper.readValue(request.getInputStream(), Map.class);
            String username = body != null && body.get("username") != null ? String.valueOf(body.get("username")).trim() : "";
            String password = body != null && body.get("password") != null ? String.valueOf(body.get("password")) : "";
            Map<String, String> creds = new HashMap<>();
            creds.put("username", stripQuotes(username));
            creds.put("password", password);
            return creds;
        } catch (Exception e) {
            Map<String, String> creds = new HashMap<>();
            creds.put("username", "");
            creds.put("password", "");
            return creds;
        }
    }

    private String stripQuotes(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }

    private static class UsernamePasswordRequestWrapper extends HttpServletRequestWrapper {
        private final Map<String, String[]> params = new HashMap<>();

        UsernamePasswordRequestWrapper(HttpServletRequest request, Map<String, String> creds) {
            super(request);
            Map<String, String[]> original = request.getParameterMap();
            if (original != null) {
                params.putAll(original);
            }
            params.put("username", new String[]{creds.getOrDefault("username", "")});
            params.put("password", new String[]{creds.getOrDefault("password", "")});
        }

        @Override
        public String getParameter(String name) {
            String[] values = params.get(name);
            return values != null && values.length > 0 ? values[0] : super.getParameter(name);
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return Collections.unmodifiableMap(params);
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return new Vector<>(params.keySet()).elements();
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = params.get(name);
            return values != null ? values : super.getParameterValues(name);
        }
    }
}

