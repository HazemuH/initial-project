package com.biomedilab.gateway.common.config;

import com.biomedilab.common.constant.SecurityConstants;
import io.github.bucket4j.BucketConfiguration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Enterprise-grade rate limiting configuration
 * Implements distributed rate limiting using Redis and Bucket4j
 * 
 * Features:
 * - Per-user rate limiting
 * - IP-based rate limiting
 * - Endpoint-specific rate limiting
 * - Distributed rate limiting across multiple instances
 * - Configurable burst and sustained rates
 * - Redis persistence for rate limit state
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class RateLimitConfig {
    
    private final RedisConnectionFactory redisConnectionFactory;
    
    /**
     * Redis template for rate limiting operations
     * Configured for optimal performance and serialization
     */
    @Bean
    public RedisTemplate<String, Object> rateLimitRedisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        
        // Use String serializer for keys and values
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }
    
    /**
     * Default rate limiting bucket for general API endpoints
     * Provides burst protection and sustained rate limiting
     */
    @Bean
    public BucketConfiguration defaultBucketConfiguration() {
        return BucketConfiguration.builder()
            .addLimit(limit -> limit
                .capacity(SecurityConstants.RATE_LIMIT_REQUESTS_PER_MINUTE)
                .refillGreedy(SecurityConstants.RATE_LIMIT_REQUESTS_PER_MINUTE, Duration.ofMinutes(1)))
            .addLimit(limit -> limit
                .capacity(SecurityConstants.RATE_LIMIT_BURST_SIZE)
                .refillGreedy(SecurityConstants.RATE_LIMIT_BURST_SIZE, Duration.ofSeconds(10)))
            .build();
    }
    
    /**
     * Authentication rate limiting bucket
     * Stricter limits for login endpoints to prevent brute force attacks
     */
    @Bean
    public BucketConfiguration authBucketConfiguration() {
        return BucketConfiguration.builder()
            .addLimit(limit -> limit.capacity(5).refillGreedy(5, Duration.ofMinutes(1)))
            .addLimit(limit -> limit.capacity(10).refillGreedy(10, Duration.ofHours(1)))
            .addLimit(limit -> limit.capacity(20).refillGreedy(20, Duration.ofDays(1)))
            .build();
    }
    
    /**
     * Admin endpoint rate limiting bucket
     * Higher limits for administrative operations
     */
    @Bean
    public BucketConfiguration adminBucketConfiguration() {
        return BucketConfiguration.builder()
            .addLimit(limit -> limit.capacity(30).refillGreedy(30, Duration.ofMinutes(1)))
            .addLimit(limit -> limit.capacity(100).refillGreedy(100, Duration.ofHours(1)))
            .build();
    }
    
    /**
     * User-specific rate limiting bucket
     * Per-user rate limiting for personalized endpoints
     */
    @Bean
    public BucketConfiguration userBucketConfiguration() {
        return BucketConfiguration.builder()
            .addLimit(limit -> limit.capacity(60).refillGreedy(60, Duration.ofMinutes(1)))
            .addLimit(limit -> limit.capacity(200).refillGreedy(200, Duration.ofHours(1)))
            .build();
    }
} 