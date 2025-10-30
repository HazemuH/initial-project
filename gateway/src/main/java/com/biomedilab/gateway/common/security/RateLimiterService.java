package com.biomedilab.gateway.common.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiterService {

	private final RedisTemplate<String, Object> redisTemplate;

	public boolean isAllowed(String key, int maxRequests, Duration window) {
		try {
			String redisKey = "RATE_LIMIT:" + key;
			Long count = redisTemplate.opsForValue().increment(redisKey);
			if (count != null && count == 1L) {
				redisTemplate.expire(redisKey, window);
			}
			return count != null && count <= maxRequests;
		} catch (Exception e) {
			log.error("Rate limiter error for key {}: {}", key, e.getMessage());
			return true; // fail-open to avoid DoS by redis outage; can switch to fail-closed if desired
		}
	}

	public boolean isAuthAllowed(String clientId) {
		return isAllowed("AUTH:" + clientId, 5, Duration.ofMinutes(1));
	}

	public boolean isDefaultAllowed(String clientId) {
		return isAllowed("DEF:" + clientId, 60, Duration.ofMinutes(1));
	}
} 