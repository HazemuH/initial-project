package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.annotation.QuerySpecification;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.specification.parser.CriteriaParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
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

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        QuerySpecification annotation = parameter.getParameterAnnotation(QuerySpecification.class);
        if (annotation == null) {
            log.warn("QuerySpecification annotation is null for parameter: {}", parameter.getParameterName());
            return null;
        }
        
        EntitySpecificationBuilder<?> builder = appContext.getBean(annotation.builder());
        String parameterName = annotation.value();
        String queryValue = webRequest.getParameter(parameterName);
        
        // Handle null or empty query values explicitly
        if (!StringUtils.hasText(queryValue)) {
            log.debug("No query parameter '{}' provided or empty value, returning null specification", parameterName);
            return null;
        }
        
        try {
            log.debug("Parsing specification from parameter '{}' with value: {}", parameterName, queryValue);
            Criteria criteria = CriteriaParser.parse(queryValue);
            return criteria.toSpecification(builder);
        } catch (Exception e) {
            log.warn("Failed to parse specification from parameter '{}' with value '{}': {}", 
                     parameterName, queryValue, e.getMessage());
            // Return null specification instead of throwing exception to maintain service availability
            return null;
        }
    }
}