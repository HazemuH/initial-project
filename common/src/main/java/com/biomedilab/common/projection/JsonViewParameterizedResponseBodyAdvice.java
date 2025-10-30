package com.biomedilab.common.projection;

import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.util.Assert;
import org.springframework.web.servlet.mvc.method.annotation.AbstractMappingJacksonResponseBodyAdvice;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;

public class JsonViewParameterizedResponseBodyAdvice extends AbstractMappingJacksonResponseBodyAdvice {

    private final JsonViewParameterConfiguration configuration;

    public JsonViewParameterizedResponseBodyAdvice(JsonViewParameterConfiguration configuration) {
        this.configuration = configuration;
        if (this.configuration != null) {
            Assert.notNull(this.configuration.getQueryKey(), "query key cannot be null");
            Assert.notEmpty(this.configuration.getValueMap(), "query value map cannot be empty");
        }
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return super.supports(returnType, converterType) && !returnType.hasMethodAnnotation(JsonView.class)
            && configuration != null;
    }

    @Override
    protected void beforeBodyWriteInternal(MappingJacksonValue bodyContainer, MediaType contentType,
        MethodParameter returnType, ServerHttpRequest request, ServerHttpResponse response) {
        UriComponents uriComponents = UriComponentsBuilder.fromUri(request.getURI()).query(request.getURI().getQuery()).build();
        String value = uriComponents.getQueryParams().getFirst(configuration.getQueryKey());
        if (value != null) {
            Class<?> clazz = configuration.getValueMap().get(value.toLowerCase(Locale.ENGLISH));
            bodyContainer.setSerializationView(clazz);
        }
    }

}