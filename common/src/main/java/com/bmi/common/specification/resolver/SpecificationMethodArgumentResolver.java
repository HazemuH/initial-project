package com.bmi.common.specification.resolver;

import com.bmi.common.specification.annotation.QuerySpecification;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.specification.parser.CriteriaParser;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class SpecificationMethodArgumentResolver implements HandlerMethodArgumentResolver {

    private final ApplicationContext appContext;

    public SpecificationMethodArgumentResolver(ApplicationContext appContext) {
        this.appContext = appContext;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        if (!parameter.hasParameterAnnotation(QuerySpecification.class)) {
            return false;
        }
        Class<?> domain = parameter.getParameterType();
        return Specification.class.equals(domain) && domain.getTypeParameters() != null
            && domain.getTypeParameters().length == 1;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        QuerySpecification annotation = parameter.getParameterAnnotation(QuerySpecification.class);
        EntitySpecificationBuilder builder = appContext.getBean(annotation.builder());
        String queryValue = webRequest.getParameter(annotation.value());
        return CriteriaParser.parse(queryValue).toSpecification(builder);
    }
}