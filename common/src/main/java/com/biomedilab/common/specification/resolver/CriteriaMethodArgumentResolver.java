package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.specification.criteria.Criterion;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
public class CriteriaMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return supportCriteria(parameter);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        CriteriaParam annotation = parameter.getParameterAnnotation(CriteriaParam.class);
        if (annotation == null) {
            log.warn("CriteriaParam annotation is null for parameter: {}", parameter.getParameterName());
            return Criteria.where(Criterion.EMPTY);
        }
        
        String parameterName = annotation.value();
        String queryValue = webRequest.getParameter(parameterName);
        
        // Handle null or empty query values explicitly
        if (!StringUtils.hasText(queryValue)) {
            log.debug("No query parameter '{}' provided or empty value, returning empty criteria", parameterName);
            return Criteria.where(Criterion.EMPTY);
        }
        
        try {
            log.debug("Parsing criteria from parameter '{}' with value: {}", parameterName, queryValue);
            return Criteria.parse(queryValue);
        } catch (Exception e) {
            log.warn("Failed to parse criteria from parameter '{}' with value '{}': {}", 
                     parameterName, queryValue, e.getMessage());
            // Return empty criteria instead of throwing exception to maintain service availability
            return Criteria.where(Criterion.EMPTY);
        }
    }

    private boolean supportCriteria(MethodParameter parameter) {
        if (!parameter.hasParameterAnnotation(CriteriaParam.class)) {
            return false;
        }
        Class<?> domain = parameter.getParameterType();
        return Criteria.class.equals(domain);
    }
}
