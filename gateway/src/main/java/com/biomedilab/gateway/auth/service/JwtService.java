package com.biomedilab.gateway.auth.service;

import com.biomedilab.gateway.auth.entity.SecurityPolicy;
import com.biomedilab.gateway.auth.entity.SuperadminUser;
import com.biomedilab.gateway.auth.repository.SecurityPolicyRepository;
import com.biomedilab.gateway.common.monitoring.SecurityMetrics;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Service for JWT token operations
 * Uses security policies for configurable token validity periods
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

	private static final String BLACKLIST_PREFIX = "JWT_BLACKLIST:";

	private final SecurityPolicyRepository securityPolicyRepository;
	private final RedisTemplate<String, Object> redisTemplate;
	private final SecurityMetrics securityMetrics;
	
	@Value("${jwt.secret}")
	private String secretKey;
	
	@Value("${jwt.issuer}")
	private String issuer;
	
	@Value("${jwt.audience}")
	private String audience;
	
	@Value("${jwt.subject-prefix}")
	private String subjectPrefix;

	/**
	 * Generate access token for superadmin user
	 * Uses security policy for token validity period
	 */
	public String generateAccessToken(SuperadminUser superadmin) {
		try {
			SecurityPolicy securityPolicy = getApplicableSecurityPolicy(true);
			long validityMillis = securityPolicy.getSuperadminSessionTimeoutMinutes() * 60 * 1000L;
			
			log.debug("Generating access token for superadmin: {} with validity: {} minutes", 
				superadmin.getUsername(), securityPolicy.getSuperadminSessionTimeoutMinutes());
			
			return generateToken(superadmin.getUsername(), "SUPERADMIN", validityMillis, "ACCESS");
		} catch (Exception e) {
			log.error("Failed to generate access token for superadmin: {}", superadmin.getUsername(), e);
			throw new RuntimeException("Failed to generate access token", e);
		}
	}

	/**
	 * Generate refresh token for superadmin user
	 * Uses security policy for token validity period
	 */
	public String generateRefreshToken(SuperadminUser superadmin) {
		try {
			SecurityPolicy securityPolicy = getApplicableSecurityPolicy(true);
			long validityMillis = securityPolicy.getRefreshTokenValidityDays() * 24 * 60 * 60 * 1000L;
			
			log.debug("Generating refresh token for superadmin: {} with validity: {} days", 
				superadmin.getUsername(), securityPolicy.getRefreshTokenValidityDays());
			
			return generateToken(superadmin.getUsername(), "SUPERADMIN", validityMillis, "REFRESH");
		} catch (Exception e) {
			log.error("Failed to generate refresh token for superadmin: {}", superadmin.getUsername(), e);
			throw new RuntimeException("Failed to generate refresh token", e);
		}
	}

	/**
	 * Generate access token for regular user
	 * Uses security policy for token validity period
	 */
	public String generateAccessToken(String username, String userType, String clientIp) {
		try {
			boolean isSuperadmin = userType != null && userType.equalsIgnoreCase("SUPERADMIN");
			SecurityPolicy securityPolicy = getApplicableSecurityPolicy(isSuperadmin);
			long validityMillis = securityPolicy.getAccessTokenValidityMinutes() * 60 * 1000L;
			
			log.debug("Generating access token for user: {} with validity: {} minutes", 
				username, securityPolicy.getAccessTokenValidityMinutes());
			
			return generateToken(username, userType, validityMillis, "ACCESS");
		} catch (Exception e) {
			log.error("Failed to generate access token for user: {}", username, e);
			throw new RuntimeException("Failed to generate access token", e);
		}
	}

	/**
	 * Generate access token including explicit authorities claims (roles and permissions)
	 */
	public String generateAccessTokenWithAuthorities(String username, String userType, String clientIp, List<String> roles, List<String> permissions) {
		try {
			boolean isSuperadmin = userType != null && userType.equalsIgnoreCase("SUPERADMIN");
			SecurityPolicy securityPolicy = getApplicableSecurityPolicy(isSuperadmin);
			long validityMillis = securityPolicy.getAccessTokenValidityMinutes() * 60 * 1000L;

			log.debug("Generating access token for user: {} with validity: {} minutes, roles: {}, permissions: {}", 
				username, securityPolicy.getAccessTokenValidityMinutes(), roles != null ? roles.size() : 0, permissions != null ? permissions.size() : 0);

			return generateTokenWithAuthorities(username, userType, validityMillis, "ACCESS", roles, permissions);
		} catch (Exception e) {
			log.error("Failed to generate access token for user: {} (with authorities)", username, e);
			throw new RuntimeException("Failed to generate access token", e);
		}
	}

	/**
	 * Generate refresh token for regular user
	 * Uses security policy for token validity period
	 */
	public String generateRefreshToken(String username, String userType, String clientIp) {
		try {
			boolean isSuperadmin = userType != null && userType.equalsIgnoreCase("SUPERADMIN");
			SecurityPolicy securityPolicy = getApplicableSecurityPolicy(isSuperadmin);
			long validityMillis = securityPolicy.getRefreshTokenValidityDays() * 24 * 60 * 60 * 1000L;
			
			log.debug("Generating refresh token for user: {} with validity: {} days", 
				username, securityPolicy.getRefreshTokenValidityDays());
			
			return generateToken(username, userType, validityMillis, "REFRESH");
		} catch (Exception e) {
			log.error("Failed to generate refresh token for user: {}", username, e);
			throw new RuntimeException("Failed to generate refresh token", e);
		}
	}

	/**
	 * Generate JWT token with specified validity period
	 */
	private String generateToken(String username, String userType, long validityMillis, String tokenType) throws JOSEException {
		Instant now = Instant.now();
		Instant expiry = now.plusMillis(validityMillis);
		
		JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
			.subject(subjectPrefix + username)
			.issuer(issuer)
			.audience(audience)
			.issueTime(Date.from(now))
			.expirationTime(Date.from(expiry))
			.notBeforeTime(Date.from(now))
			.claim("username", username)
			.claim("userType", userType)
			.claim("tokenType", tokenType)
			.claim("roles", userType != null && userType.equals("SUPERADMIN") ? List.of("SUPERADMIN") : List.of("USER"))
			.build();

		SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
		signedJWT.sign(new MACSigner(secretKey));

		log.debug("Generated {} token for user: {} with expiry: {}", 
			tokenType, username, LocalDateTime.ofInstant(expiry, ZoneId.systemDefault()));
		
		return signedJWT.serialize();
	}

	private String generateTokenWithAuthorities(String username, String userType, long validityMillis, String tokenType, List<String> roles, List<String> permissions) throws JOSEException {
		Instant now = Instant.now();
		Instant expiry = now.plusMillis(validityMillis);

		List<String> rolesClaim = roles != null && !roles.isEmpty() ? roles : (userType != null && userType.equals("SUPERADMIN") ? List.of("SUPERADMIN") : List.of());
		List<String> permsClaim = permissions != null ? permissions : List.of();

		JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
			.subject(subjectPrefix + username)
			.issuer(issuer)
			.audience(audience)
			.issueTime(Date.from(now))
			.expirationTime(Date.from(expiry))
			.notBeforeTime(Date.from(now))
			.claim("username", username)
			.claim("userType", userType)
			.claim("tokenType", tokenType)
			.claim("roles", rolesClaim)
			.claim("permissions", permsClaim)
			.build();

		SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
		signedJWT.sign(new MACSigner(secretKey));

		log.debug("Generated {} token (with authorities) for user: {} with expiry: {}", 
			tokenType, username, LocalDateTime.ofInstant(expiry, ZoneId.systemDefault()));

		return signedJWT.serialize();
	}

	public boolean validateAccessToken(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWSVerifier verifier = new MACVerifier(secretKey);
			
			if (!signedJWT.verify(verifier)) {
				log.warn("JWT signature verification failed");
				return false;
			}
			
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			
			if (claimsSet.getExpirationTime().before(new Date())) {
				log.warn("JWT token is expired");
				securityMetrics.recordJwtExpired();
				return false;
			}
			
			if (claimsSet.getNotBeforeTime().after(new Date())) {
				log.warn("JWT token is not yet valid");
				return false;
			}
			
			if (!issuer.equals(claimsSet.getIssuer()) || 
				!audience.equals(claimsSet.getAudience().get(0))) {
				log.warn("JWT token has invalid issuer or audience");
				return false;
			}
			
			String tokenType = claimsSet.getStringClaim("tokenType");
			if (!"ACCESS".equals(tokenType)) {
				log.warn("Invalid token type: {}", tokenType);
				return false;
			}
			
			if (isTokenBlacklisted(token)) {
				log.warn("Token is blacklisted");
				securityMetrics.recordJwtBlacklisted();
				return false;
			}
			
			log.debug("JWT access token validation successful for user: {}", claimsSet.getSubject());
			securityMetrics.recordJwtValidated();
			return true;
			
		} catch (ParseException | JOSEException e) {
			log.warn("JWT token validation failed", e);
			return false;
		}
	}

	public boolean validateRefreshToken(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWSVerifier verifier = new MACVerifier(secretKey);
			
			if (!signedJWT.verify(verifier)) {
				log.warn("JWT signature verification failed");
				return false;
			}
			
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			
			if (claimsSet.getExpirationTime().before(new Date())) {
				log.warn("JWT token is expired");
				securityMetrics.recordJwtExpired();
				return false;
			}
			
			if (claimsSet.getNotBeforeTime().after(new Date())) {
				log.warn("JWT token is not yet valid");
				return false;
			}
			
			if (!issuer.equals(claimsSet.getIssuer()) || 
				!audience.equals(claimsSet.getAudience().get(0))) {
				log.warn("JWT token has invalid issuer or audience");
				return false;
			}
			
			String tokenType = claimsSet.getStringClaim("tokenType");
			if (!"REFRESH".equals(tokenType)) {
				log.warn("Invalid token type: {}", tokenType);
				return false;
			}
			
			if (isTokenBlacklisted(token)) {
				log.warn("Token is blacklisted");
				securityMetrics.recordJwtBlacklisted();
				return false;
			}
			
			log.debug("JWT refresh token validation successful for user: {}", claimsSet.getSubject());
			securityMetrics.recordJwtValidated();
			return true;
			
		} catch (ParseException | JOSEException e) {
			log.warn("JWT token validation failed", e);
			return false;
		}
	}

	public String extractUsername(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			String subject = claimsSet.getSubject();
			
			if (subject != null && subject.startsWith(subjectPrefix)) {
				return subject.substring(subjectPrefix.length());
			}
			
			return null;
		} catch (ParseException e) {
			log.warn("Failed to extract username from JWT token", e);
			return null;
		}
	}

	public String extractUserType(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			return claimsSet.getStringClaim("userType");
		} catch (ParseException e) {
			log.warn("Failed to extract user type from JWT token", e);
			return null;
		}
	}

	public boolean isTokenExpired(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			return claimsSet.getExpirationTime().before(new Date());
		} catch (ParseException e) {
			log.warn("Failed to check token expiration", e);
			return true;
		}
	}

	public LocalDateTime getTokenExpiration(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
			Date expirationTime = claimsSet.getExpirationTime();
			
			if (expirationTime != null) {
				return LocalDateTime.ofInstant(expirationTime.toInstant(), ZoneId.systemDefault());
			}
			
			return null;
		} catch (ParseException e) {
			log.warn("Failed to get token expiration time", e);
			return null;
		}
	}

	/**
	 * Blacklist token (for logout) by storing its hash in Redis with TTL until expiration
	 */
	public void blacklistToken(String token) {
		try {
			String key = BLACKLIST_PREFIX + sha256(token);
			Long ttlSeconds = computeTtlSeconds(token);
			if (ttlSeconds == null || ttlSeconds <= 0) {
				// Already expired or invalid
				return;
			}
			redisTemplate.opsForValue().set(key, "1", ttlSeconds, TimeUnit.SECONDS);
			log.debug("Token blacklisted with TTL {}s: {}", ttlSeconds, key);
		} catch (Exception e) {
			log.error("Failed to blacklist token", e);
		}
	}

	/**
	 * Check if token is blacklisted (exists in Redis)
	 */
	public boolean isTokenBlacklisted(String token) {
		try {
			String key = BLACKLIST_PREFIX + sha256(token);
			Boolean exists = redisTemplate.hasKey(key);
			return Boolean.TRUE.equals(exists);
		} catch (Exception e) {
			log.error("Failed to check token blacklist status", e);
			return true; // Fail secure - assume blacklisted if check fails
		}
	}

	private Long computeTtlSeconds(String token) {
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			Date exp = signedJWT.getJWTClaimsSet().getExpirationTime();
			if (exp == null) return null;
			long seconds = (exp.getTime() - System.currentTimeMillis()) / 1000L;
			return Math.max(seconds, 0);
		} catch (ParseException e) {
			log.warn("Failed to parse token for TTL computation", e);
			return null;
		}
	}

	private String sha256(String input) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(hash.length * 2);
			for (byte b : hash) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 algorithm not available", e);
		}
	}

	private SecurityPolicy getApplicableSecurityPolicy(boolean isSuperadmin) {
		try {
			List<SecurityPolicy> policies = securityPolicyRepository.findByActiveTrue();
			if (policies.isEmpty()) {
				log.warn("No active security policy found, using default values");
				return createDefaultSecurityPolicy();
			}
			SecurityPolicy policy = policies.get(0);
			log.debug("Retrieved security policy: {} for user type: {}", 
				policy.getPolicyName(), isSuperadmin ? "SUPERADMIN" : "REGULAR_USER");
			return policy;
		} catch (Exception e) {
			log.error("Error retrieving security policy for user type: {}", isSuperadmin ? "SUPERADMIN" : "REGULAR_USER", e);
			return createDefaultSecurityPolicy();
		}
	}

	private SecurityPolicy createDefaultSecurityPolicy() {
		SecurityPolicy policy = new SecurityPolicy();
		policy.setPolicyName("DEFAULT_POLICY");
		policy.setPolicyDescription("Default security policy");
		policy.setMaxFailedAttempts(5);
		policy.setSessionTimeoutMinutes(15);
		policy.setAccessTokenValidityMinutes(15);
		policy.setRefreshTokenValidityDays(14);
		policy.setMinIdleActivityMinutes(15);
		policy.setPasswordMinLength(8);
		policy.setPasswordExpiryDays(90);
		policy.setAccountLockoutMinutes(30);
		policy.setSuperadminMaxFailedAttempts(3);
		policy.setSuperadminSessionTimeoutMinutes(60);
		policy.setLdapConnectionTimeoutMs(5000);
		policy.setLdapReadTimeoutMs(10000);
		policy.setEnableForgotPassword(false);
		policy.setEnableUserPasswordChange(false);
		policy.setEnableAdminPasswordReset(true);
		policy.setActive(true);
		return policy;
	}
} 
