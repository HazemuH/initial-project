package com.biomedilab.common.resolver;

import com.biomedilab.common.exception.DataNotFoundException;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.mvc.method.annotation.PathVariableMethodArgumentResolver;

import jakarta.persistence.Entity;

public class PathVariableCheckingMethodArgumentResolver implements HandlerMethodArgumentResolver {

    private final PathVariableMethodArgumentResolver resolver = new PathVariableMethodArgumentResolver();

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return resolver.supportsParameter(parameter);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        Object object = resolver.resolveArgument(parameter, mavContainer, webRequest, binderFactory);
        MethodParameter nestedParameter = parameter.nestedIfOptional();
        Class<?> clazz = nestedParameter.getNestedParameterType();
        if (object == null && AnnotationUtils.findAnnotation(clazz, Entity.class) != null) {
            throw new DataNotFoundException(clazz);
        }
        return object;
    }
}