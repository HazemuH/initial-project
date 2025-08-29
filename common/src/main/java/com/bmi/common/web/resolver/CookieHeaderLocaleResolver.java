package com.bmi.common.web.resolver;

import org.springframework.util.StringUtils;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;

public class CookieHeaderLocaleResolver extends CookieLocaleResolver {

    @Override
    protected Locale determineDefaultLocale(HttpServletRequest request) {
        String acceptLanguage = request.getHeader("Accept-Language");
        if (StringUtils.isEmpty(acceptLanguage)) {
            return super.determineDefaultLocale(request);
        }
        return request.getLocale();
    }

}
