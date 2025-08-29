package com.bmi.common.security;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.web.ErrorProperties;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Optional;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@Order(1)
public class WebSecurityAutoConfiguration {

	public static final String[] IGNORED_ANT_PATTERNS = {
		"/css/**", "/js/**", "/images/**", "/webjars/**", "/**/favicon.ico"
	};

	public static final String[] SWAGGER_ANT_PATTERNS = {
		"/swagger-ui.html", "/swagger-resources/**", "/v2/api-docs",
	};

	private final String[] ignoredAntPatterns;

	public WebSecurityAutoConfiguration(ServerProperties serverProperties) {
		String errorPattern = Optional.ofNullable(serverProperties)
			.map(ServerProperties::getError)
			.map(ErrorProperties::getPath)
			.orElse("/error");
		this.ignoredAntPatterns = Stream
			.concat(Stream.of(IGNORED_ANT_PATTERNS, SWAGGER_ANT_PATTERNS).flatMap(Stream::of), Stream.of(errorPattern))
			.distinct()
			.toArray(String[]::new);
	}

	@Bean
	@ConditionalOnMissingBean(SecurityFilterChain.class)
	SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.securityMatcher(EndpointRequest.toAnyEndpoint())
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(ignoredAntPatterns).permitAll()
				.anyRequest().permitAll()
			)
			.httpBasic(Customizer.withDefaults());
		return http.build();
	}
}
