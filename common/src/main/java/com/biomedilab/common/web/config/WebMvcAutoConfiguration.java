package com.biomedilab.common.web.config;

import com.biomedilab.common.resolver.PathVariableCheckingMethodArgumentResolver;
import com.biomedilab.common.specification.resolver.CriteriaMethodArgumentResolver;
import com.biomedilab.common.specification.resolver.SpecificationMethodArgumentResolver;
import com.fasterxml.jackson.databind.Module;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;

/**
 * Auto-configuration for Web MVC components in BIOMEDILAB Common module
 * Provides common argument resolvers for criteria-based filtering and specification support
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcAutoConfiguration implements WebMvcConfigurer {
    
    private final ApplicationContext applicationContext;
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        // Enable entity binding from path variables (e.g., @PathVariable("id") User user)
        argumentResolvers.add(new PathVariableCheckingMethodArgumentResolver());
        
        // Enable criteria and specification filtering (e.g., @CriteriaParam Criteria criteria)
        argumentResolvers.add(new CriteriaMethodArgumentResolver());
        argumentResolvers.add(new SpecificationMethodArgumentResolver(applicationContext));
    }

    /**
     * Use Accept-Language header based locale resolver to avoid deprecated CookieLocaleResolver APIs
     */
    @Bean
    @ConditionalOnMissingBean(name = "localeResolver")
    public AcceptHeaderLocaleResolver localeResolver() {
        return new AcceptHeaderLocaleResolver();
    }

    @Bean
    @ConditionalOnClass(name = "com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule")
    public Module hibernate5JakartaModule() {
        try {
            Class<?> clazz = Class.forName("com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule");
            return (Module) clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to instantiate Hibernate5JakartaModule", e);
        }
    }
}
