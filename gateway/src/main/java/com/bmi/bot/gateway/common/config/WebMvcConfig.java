package com.bmi.bot.gateway.common.config;

import com.bmi.common.resolver.PathVariableCheckingMethodArgumentResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        // Enable entity binding from path variables (e.g., @PathVariable("id") User user)
        argumentResolvers.add(new PathVariableCheckingMethodArgumentResolver());
    }
} 