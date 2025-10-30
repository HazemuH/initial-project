package com.biomedilab.gateway.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Enterprise-grade Redis configuration
 * Implements secure, high-performance Redis setup with caching and session management
 * 
 * Features:
 * - Secure connection configuration
 * - Optimized serialization for performance
 * - Multi-tier caching strategy
 * - Session management configuration
 * - Rate limiting support
 * - Health monitoring and metrics
 */
@Slf4j
@Configuration
@EnableCaching
@RequiredArgsConstructor
public class RedisConfig {
    
    private final RedisProperties redisProperties;

    /**
     * Primary Redis connection factory
     * Configured for production use with security and performance optimizations
     */
    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        
        // Connection configuration
        config.setHostName(redisProperties.getHost());
        config.setPort(redisProperties.getPort());
        config.setPassword(redisProperties.getPassword());
        config.setDatabase(redisProperties.getDatabase());
        
        // Connection pool configuration
        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.setShareNativeConnection(false); // Better for production
        
        // Timeout configuration - use modern methods
        // Note: Modern timeout configuration is handled via properties
        
        factory.afterPropertiesSet();
        
        log.info("Redis connection factory configured for host: {}:{}", 
            config.getHostName(), config.getPort());
        
        return factory;
    }
    
    /**
     * Redis template for general operations
     * Optimized serialization and connection handling
     */
    @Bean
    @Primary
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // Key serialization - always use String for keys
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // Value serialization - JSON for complex objects, String for simple values
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // Enable transaction support
        template.setEnableTransactionSupport(true);
        
        // Optimize for performance
        template.setEnableDefaultSerializer(false);
        template.setDefaultSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        
        log.info("Redis template configured with optimized serialization");
        
        return template;
    }
    
    /**
     * Redis template for session management
     * Optimized for session data with specific serialization
     */
    @Bean
    public RedisTemplate<String, Object> sessionRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // Session-specific serialization
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // Session-specific configuration
        template.setEnableTransactionSupport(false); // Sessions don't need transactions
        template.setEnableDefaultSerializer(false);
        
        template.afterPropertiesSet();
        
        log.info("Session Redis template configured");
        
        return template;
    }
    
    /**
     * Cache manager configuration
     * Multi-tier caching strategy with TTL management
     */
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Default cache configuration
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30)) // Default TTL
            .disableCachingNullValues() // Don't cache null values
            .prefixCacheNameWith("BIOMEDILAB_API:"); // Namespace for cache keys
        
        // Specific cache configurations
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // User cache - longer TTL for user data
        cacheConfigurations.put("users", defaultConfig.entryTtl(Duration.ofHours(1)));
        
        // Security policy cache - longer TTL for security settings
        cacheConfigurations.put("security_policies", defaultConfig.entryTtl(Duration.ofHours(2)));
        
        // Session cache - shorter TTL for sessions
        cacheConfigurations.put("sessions", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        
        // Rate limit cache - very short TTL for rate limiting
        cacheConfigurations.put("rate_limits", defaultConfig.entryTtl(Duration.ofMinutes(1)));
        
        // Audit log cache - medium TTL for audit data
        cacheConfigurations.put("audit_logs", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        RedisCacheManager cacheManager = RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(defaultConfig)
            .withInitialCacheConfigurations(cacheConfigurations)
            .transactionAware() // Enable transaction awareness
            .build();
        
        log.info("Cache manager configured with {} specific cache configurations", 
            cacheConfigurations.size());
        
        return cacheManager;
    }
    
    /**
     * Cache manager builder customizer
     * Provides additional cache configuration options
     */
    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> {
            // Enable cache statistics
            builder.enableStatistics();
            
            log.info("Redis cache manager builder customized");
        };
    }
} 