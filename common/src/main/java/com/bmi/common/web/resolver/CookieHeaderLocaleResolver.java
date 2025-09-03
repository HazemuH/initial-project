package com.bmi.common.web.resolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

import java.util.Locale;

public class CookieHeaderLocaleResolver extends CookieLocaleResolver {

    @Override
    protected Locale determineDefaultLocale(HttpServletRequest request) {
        String acceptLanguage = request.getHeader("Accept-Language");
        if (!StringUtils.hasText(acceptLanguage)) {
            return getDefaultLocale();
        }
        return request.getLocale();
    }

}
