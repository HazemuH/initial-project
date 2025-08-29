package com.bmi.common.specification.resolver;

import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class CriteriaMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return supportCriteria(parameter);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        CriteriaParam annotation = parameter.getParameterAnnotation(CriteriaParam.class);
        String queryValue = webRequest.getParameter(annotation.value());
        return Criteria.parse(queryValue);
    }

    private boolean supportCriteria(MethodParameter parameter) {
        if (!parameter.hasParameterAnnotation(CriteriaParam.class)) {
            return false;
        }
        Class<?> domain = parameter.getParameterType();
        return Criteria.class.equals(domain);
    }
}
