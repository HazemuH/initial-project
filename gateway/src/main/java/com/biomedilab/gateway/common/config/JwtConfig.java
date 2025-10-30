package com.biomedilab.gateway.common.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Slf4j
@Configuration
public class JwtConfig {

	@Value("${jwt.secret}")
	private String jwtSecret;

	@PostConstruct
	public void logJwtConfig() {
		int len = jwtSecret != null ? jwtSecret.length() : 0;
		log.info("JWT encoder configured with symmetric key (length: {} chars)", len);
	}

	@Bean
	public JwtEncoder jwtEncoder() {
		SecretKey secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
	}
} 