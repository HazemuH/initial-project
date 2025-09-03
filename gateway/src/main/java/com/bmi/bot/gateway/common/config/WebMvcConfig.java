package com.bmi.bot.gateway.common.config;

import com.bmi.common.resolver.PathVariableCheckingMethodArgumentResolver;
import com.bmi.common.specification.resolver.CriteriaMethodArgumentResolver;
import com.bmi.common.specification.resolver.SpecificationMethodArgumentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    
    private final ApplicationContext applicationContext;
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        // Enable entity binding from path variables (e.g., @PathVariable("id") User user)
        argumentResolvers.add(new PathVariableCheckingMethodArgumentResolver());
        
        // Enable criteria and specification filtering (e.g., @CriteriaParam Criteria criteria)
        argumentResolvers.add(new CriteriaMethodArgumentResolver());
        argumentResolvers.add(new SpecificationMethodArgumentResolver(applicationContext));
    }
} 