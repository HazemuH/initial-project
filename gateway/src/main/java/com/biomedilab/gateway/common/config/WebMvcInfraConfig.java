package com.biomedilab.gateway.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.ForwardedHeaderFilter;

@Configuration
public class WebMvcInfraConfig {

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE + 10)
	public ForwardedHeaderFilter forwardedHeaderFilter() {
		return new ForwardedHeaderFilter();
	}
} 