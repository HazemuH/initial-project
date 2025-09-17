package com.bmi.bot.gateway.common.config;

import com.bmi.bot.gateway.common.security.SuperadminPermissionEvaluator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;

@Configuration
@RequiredArgsConstructor
public class MethodSecurityConfig {

	private final SuperadminPermissionEvaluator superadminPermissionEvaluator;

	@Bean
	@Primary
	public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
		DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
		handler.setPermissionEvaluator(superadminPermissionEvaluator);
		return handler;
	}
} 
