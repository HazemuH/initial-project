package com.biomedilab.common.security;

import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RestrictionWebAuthenticationDetailsSource implements
    AuthenticationDetailsSource<HttpServletRequest, RestrictionWebAuthenticationDetails> {

    private static final String X_FORWARDED_FOR = "X-Forwarded-For";

    @Override
    public RestrictionWebAuthenticationDetails buildDetails(HttpServletRequest context) {
        List<String> forwardedAddress = Optional.ofNullable(context.getHeader(X_FORWARDED_FOR))
            .map(header -> Stream.of(header.split(",")))
            .orElse(Stream.empty())
            .map(String::trim)
            .filter(StringUtils::hasText)
            .collect(Collectors.toList());
        return new RestrictionWebAuthenticationDetails(context, forwardedAddress);
    }
}
