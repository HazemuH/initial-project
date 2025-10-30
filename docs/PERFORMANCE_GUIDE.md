# Performance Guide - BIOMEDILAB API

## Table of Contents
1. [Performance Overview](#performance-overview)
2. [JVM Optimization](#jvm-optimization)
3. [Database Performance](#database-performance)
4. [Caching Strategy](#caching-strategy)
5. [API Optimization](#api-optimization)
6. [Monitoring & Metrics](#monitoring--metrics)
7. [Load Testing](#load-testing)
8. [Performance Troubleshooting](#performance-troubleshooting)

## Performance Overview

> Last updated: August 2025

### Performance Goals
| Metric | Target | Current |
|--------|--------|---------|
| Response Time (p99) | < 100ms | 85ms |
| Throughput | > 10,000 RPS | 12,000 RPS |
| Error Rate | < 0.1% | 0.05% |
| CPU Usage | < 70% | 65% |
| Memory Usage | < 80% | 75% |
| Database Connection Pool | < 80% | 70% |

### Performance Architecture
```
┌─────────────────────────────────────────────┐
│         CDN (Static Content)                 │
└─────────────────────────────────────────────┘
                    │
┌─────────────────────────────────────────────┐
│      Load Balancer (Connection Pool)         │
└─────────────────────────────────────────────┘
                    │
┌─────────────────────────────────────────────┐
│    Application Layer (Optimized JVM)         │
│  - Connection Pooling                        │
│  - Thread Pool Optimization                  │
│  - Async Processing                          │
└─────────────────────────────────────────────┘
                    │
┌─────────────────────────────────────────────┐
│      Cache Layer (Redis Cluster)             │
│  - L1: Local Cache (Caffeine)                │
│  - L2: Distributed Cache (Redis)             │
└─────────────────────────────────────────────┘
                    │
┌─────────────────────────────────────────────┐
│    Database (Read Replicas)                  │
│  - Connection Pooling                        │
│  - Query Optimization                        │
│  - Proper Indexing                           │
└─────────────────────────────────────────────┘
```

## JVM Optimization

### Memory Configuration
```bash
# Production JVM Settings
JAVA_OPTS="-server \
  -Xms4g \
  -Xmx4g \
  -XX:MetaspaceSize=256m \
  -XX:MaxMetaspaceSize=512m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+ParallelRefProcEnabled \
  -XX:+UseStringDeduplication \
  -XX:+OptimizeStringConcat \
  -XX:+UseCompressedOops \
  -XX:+UseCompressedClassPointers"

# GC Logging
JAVA_OPTS="$JAVA_OPTS \
  -Xlog:gc*:file=/app/logs/gc.log:time,uptime,level,tags:filecount=10,filesize=10M \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/app/dumps/"

# Performance Monitoring
JAVA_OPTS="$JAVA_OPTS \
  -Dcom.sun.management.jmxremote \
  -Dcom.sun.management.jmxremote.port=9010 \
  -Dcom.sun.management.jmxremote.authenticate=false \
  -Dcom.sun.management.jmxremote.ssl=false"
```

### Thread Pool Optimization
```java
@Configuration
public class ThreadPoolConfig {
    
    @Bean
    public ThreadPoolTaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("app-async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
    
    @Bean
    public TaskExecutor databaseTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("db-async-");
        executor.initialize();
        return executor;
    }
}
```

### Virtual Threads (Java 21)
```java
@Configuration
@EnableAsync
public class VirtualThreadConfig {
    
    @Bean
    public ExecutorService virtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
    
    @Bean
    public AsyncConfigurer asyncConfigurer() {
        return new AsyncConfigurer() {
            @Override
            public Executor getAsyncExecutor() {
                return command -> Thread.startVirtualThread(command);
            }
        };
    }
}
```

## Database Performance

### Connection Pool Optimization
```yaml
spring:
  datasource:
    hikari:
      pool-name: BIOMEDILAB-API-Pool
      maximum-pool-size: 30
      minimum-idle: 10
      idle-timeout: 300000
      connection-timeout: 20000
      max-lifetime: 1200000
      leak-detection-threshold: 60000
      validation-timeout: 3000
      connection-test-query: SELECT 1
      data-source-properties:
        cachePrepStmts: true
        prepStmtCacheSize: 250
        prepStmtCacheSqlLimit: 2048
        useServerPrepStmts: true
        useLocalSessionState: true
        rewriteBatchedStatements: true
        cacheResultSetMetadata: true
        cacheServerConfiguration: true
        elideSetAutoCommits: true
        maintainTimeStats: false
```

### Query Optimization
```java
@Repository
public class OptimizedUserRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    // Use projection for read-only queries
    @Query("SELECT new com.biomedilab.dto.UserSummaryDTO(u.id, u.username, u.email, u.status) " +
           "FROM User u WHERE u.status = :status")
    List<UserSummaryDTO> findActiveUserSummaries(@Param("status") String status);
    
    // Batch operations
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :timestamp WHERE u.id IN :userIds")
    void batchUpdateLastLogin(@Param("userIds") List<String> userIds, 
                             @Param("timestamp") LocalDateTime timestamp);
    
    // Use native query for complex operations
    @Query(value = "WITH active_sessions AS (" +
                   "  SELECT user_id, COUNT(*) as session_count " +
                   "  FROM user_sessions " +
                   "  WHERE expires_at > NOW() " +
                   "  GROUP BY user_id" +
                   ") " +
                   "SELECT u.*, COALESCE(s.session_count, 0) as active_sessions " +
                   "FROM users u " +
                   "LEFT JOIN active_sessions s ON u.id = s.user_id " +
                   "WHERE u.status = 'ACTIVE'", 
           nativeQuery = true)
    List<Object[]> findUsersWithSessionCount();
}
```

### Index Strategy
```sql
-- Primary indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_created_at ON users(created_at DESC);

-- Composite indexes for common queries
CREATE INDEX idx_users_status_created ON users(status, created_at DESC);
CREATE INDEX idx_sessions_user_expires ON user_sessions(user_id, expires_at);
CREATE INDEX idx_audit_user_timestamp ON audit_logs(username, created_at DESC);

-- Partial indexes for specific conditions
CREATE INDEX idx_users_active ON users(status) WHERE status = 'ACTIVE';
CREATE INDEX idx_sessions_active ON user_sessions(expires_at) WHERE expires_at > NOW();

-- Full-text search index
CREATE INDEX idx_users_search ON users USING gin(to_tsvector('english', 
    username || ' ' || email || ' ' || COALESCE(full_name, '')));
```

### Database Partitioning
```sql
-- Partition audit logs by month
CREATE TABLE audit_logs (
    id BIGSERIAL,
    username VARCHAR(50),
    action VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

-- Create partitions
CREATE TABLE audit_logs_2024_01 PARTITION OF audit_logs
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');
CREATE TABLE audit_logs_2024_02 PARTITION OF audit_logs
    FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');

-- Automated partition creation
CREATE OR REPLACE FUNCTION create_monthly_partition()
RETURNS void AS $$
DECLARE
    start_date date;
    end_date date;
    partition_name text;
BEGIN
    start_date := date_trunc('month', CURRENT_DATE);
    end_date := start_date + interval '1 month';
    partition_name := 'audit_logs_' || to_char(start_date, 'YYYY_MM');
    
    EXECUTE format('CREATE TABLE IF NOT EXISTS %I PARTITION OF audit_logs
                    FOR VALUES FROM (%L) TO (%L)',
                   partition_name, start_date, end_date);
END;
$$ LANGUAGE plpgsql;
```

## Caching Strategy

### Multi-Level Caching
```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    // Level 1: Local Cache (Caffeine)
    @Bean
    public CacheManager localCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .recordStats());
        return cacheManager;
    }
    
    // Level 2: Distributed Cache (Redis)
    @Bean
    @Primary
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30))
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJackson2JsonRedisSerializer()));
        
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(config)
            .withInitialCacheConfigurations(getCacheConfigurations())
            .build();
    }
    
    private Map<String, RedisCacheConfiguration> getCacheConfigurations() {
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        
        // User cache - 1 hour
        cacheConfigs.put("users", RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1)));
        
        // Permission cache - 30 minutes
        cacheConfigs.put("permissions", RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30)));
        
        // Session cache - 24 hours
        cacheConfigs.put("sessions", RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(24)));
        
        return cacheConfigs;
    }
}
```

### Cache Implementation
```java
@Service
public class CachedUserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CacheManager cacheManager;
    
    @Cacheable(value = "users", key = "#username", unless = "#result == null")
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
    
    @CachePut(value = "users", key = "#user.username")
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    @CacheEvict(value = "users", key = "#username")
    public void deleteUser(String username) {
        userRepository.deleteByUsername(username);
    }
    
    @CacheEvict(value = "users", allEntries = true)
    @Scheduled(fixedDelay = 3600000) // Every hour
    public void evictAllUsersCache() {
        log.info("Evicting all users cache");
    }
    
    // Cache warming
    @PostConstruct
    public void warmCache() {
        CompletableFuture.runAsync(() -> {
            log.info("Warming user cache");
            List<User> activeUsers = userRepository.findByStatus("ACTIVE");
            activeUsers.forEach(user -> 
                cacheManager.getCache("users").put(user.getUsername(), user));
            log.info("Cached {} active users", activeUsers.size());
        });
    }
}
```

### Redis Pipeline Operations
```java
@Component
public class RedisPipelineService {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    public void batchSet(Map<String, String> data) {
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            StringRedisConnection stringRedisConn = (StringRedisConnection) connection;
            data.forEach((key, value) -> {
                stringRedisConn.setEx(key, 3600, value);
            });
            return null;
        });
    }
    
    public List<String> batchGet(List<String> keys) {
        return redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            StringRedisConnection stringRedisConn = (StringRedisConnection) connection;
            keys.forEach(stringRedisConn::get);
            return null;
        }).stream()
         .map(obj -> (String) obj)
         .collect(Collectors.toList());
    }
}
```

## API Optimization

### Response Compression
```java
@Configuration
public class CompressionConfig {
    
    @Bean
    public FilterRegistrationBean<CompressingFilter> compressingFilterRegistration() {
        FilterRegistrationBean<CompressingFilter> registration = 
            new FilterRegistrationBean<>();
        registration.setFilter(new CompressingFilter());
        registration.addUrlPatterns("/api/*");
        registration.setOrder(1);
        return registration;
    }
}

// application.yml
server:
  compression:
    enabled: true
    mime-types: application/json,application/xml,text/html,text/xml,text/plain
    min-response-size: 1024
```

### Pagination Optimization
```java
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    @GetMapping
    public ResponseEntity<PagedResponse<UserDTO>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        
        // Limit maximum page size
        size = Math.min(size, 100);
        
        // Use projection for better performance
        Page<UserProjection> users = userRepository.findAllProjectedBy(
            PageRequest.of(page, size, parseSort(sort)));
        
        // Convert to DTOs
        List<UserDTO> userDTOs = users.getContent().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
        
        // Build response with pagination metadata
        PagedResponse<UserDTO> response = PagedResponse.<UserDTO>builder()
            .content(userDTOs)
            .page(page)
            .size(size)
            .totalElements(users.getTotalElements())
            .totalPages(users.getTotalPages())
            .last(users.isLast())
            .build();
        
        return ResponseEntity.ok()
            .header("X-Total-Count", String.valueOf(users.getTotalElements()))
            .header("X-Page-Number", String.valueOf(page))
            .header("X-Page-Size", String.valueOf(size))
            .body(response);
    }
}
```

### Async Processing
```java
@Service
public class AsyncUserService {
    
    @Async("applicationTaskExecutor")
    public CompletableFuture<List<User>> findUsersAsync(String status) {
        return CompletableFuture.completedFuture(
            userRepository.findByStatus(status));
    }
    
    @Async("databaseTaskExecutor")
    public CompletableFuture<Void> processUserBatch(List<User> users) {
        users.parallelStream().forEach(user -> {
            // Process user
            processUser(user);
        });
        return CompletableFuture.completedFuture(null);
    }
    
    // Bulk operations with CompletableFuture
    public CompletableFuture<BulkOperationResult> bulkUpdateUsers(
            List<UpdateUserRequest> requests) {
        
        List<CompletableFuture<User>> futures = requests.stream()
            .map(request -> CompletableFuture.supplyAsync(() -> 
                updateUser(request), virtualThreadExecutor))
            .collect(Collectors.toList());
        
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> {
                List<User> results = futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
                
                return new BulkOperationResult(
                    results.size(),
                    0,
                    Collections.emptyList()
                );
            });
    }
}
```

### GraphQL Optimization
```java
@Component
public class UserDataFetcher {
    
    // DataLoader for N+1 query prevention
    @Bean
    public DataLoader<String, User> userDataLoader() {
        return DataLoaderFactory.newDataLoader((List<String> userIds) -> 
            CompletableFuture.supplyAsync(() -> 
                userRepository.findAllById(userIds)));
    }
    
    // Batch loading roles
    @Bean
    public DataLoader<String, List<Role>> userRolesDataLoader() {
        return DataLoaderFactory.newDataLoader((List<String> userIds) -> 
            CompletableFuture.supplyAsync(() -> {
                Map<String, List<Role>> roleMap = new HashMap<>();
                List<UserRole> userRoles = userRoleRepository.findByUserIdIn(userIds);
                
                userRoles.forEach(ur -> 
                    roleMap.computeIfAbsent(ur.getUserId(), k -> new ArrayList<>())
                           .add(ur.getRole()));
                
                return userIds.stream()
                    .map(id -> roleMap.getOrDefault(id, Collections.emptyList()))
                    .collect(Collectors.toList());
            }));
    }
}
```

## Monitoring & Metrics

### Custom Metrics
```java
@Component
public class PerformanceMetrics {
    
    private final MeterRegistry meterRegistry;
    private final Timer dbQueryTimer;
    private final Counter cacheHitCounter;
    private final Counter cacheMissCounter;
    private final Gauge activeSessionsGauge;
    
    public PerformanceMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Database query timer
        this.dbQueryTimer = Timer.builder("db.query.duration")
            .description("Database query duration")
            .register(meterRegistry);
        
        // Cache metrics
        this.cacheHitCounter = Counter.builder("cache.hits")
            .description("Cache hit count")
            .register(meterRegistry);
        
        this.cacheMissCounter = Counter.builder("cache.misses")
            .description("Cache miss count")
            .register(meterRegistry);
        
        // Active sessions gauge
        this.activeSessionsGauge = Gauge.builder("sessions.active", this::getActiveSessionCount)
            .description("Number of active sessions")
            .register(meterRegistry);
    }
    
    public void recordDbQuery(Runnable query) {
        dbQueryTimer.record(query);
    }
    
    public void recordCacheHit() {
        cacheHitCounter.increment();
    }
    
    public void recordCacheMiss() {
        cacheMissCounter.increment();
    }
}
```

### Performance Monitoring Dashboard
```java
@RestController
@RequestMapping("/api/v1/performance")
public class PerformanceController {
    
    @GetMapping("/metrics")
    public PerformanceMetricsDTO getMetrics() {
        return PerformanceMetricsDTO.builder()
            .jvm(getJvmMetrics())
            .database(getDatabaseMetrics())
            .cache(getCacheMetrics())
            .api(getApiMetrics())
            .build();
    }
    
    private JvmMetrics getJvmMetrics() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        
        return JvmMetrics.builder()
            .heapUsed(heapUsage.getUsed())
            .heapMax(heapUsage.getMax())
            .gcCount(getGcCount())
            .gcTime(getGcTime())
            .threadCount(ManagementFactory.getThreadMXBean().getThreadCount())
            .build();
    }
}
```

## Load Testing

### JMeter Test Plan
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="BIOMEDILAB API Load Test">
      <elementProp name="TestPlan.user_defined_variables" elementType="Arguments">
        <collectionProp name="Arguments.arguments">
          <elementProp name="BASE_URL" elementType="Argument">
            <stringProp name="Argument.name">BASE_URL</stringProp>
            <stringProp name="Argument.value">https://api.biomedilab.co.id</stringProp>
          </elementProp>
        </collectionProp>
      </elementProp>
    </TestPlan>
    <hashTree>
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="API Users">
        <intProp name="ThreadGroup.num_threads">1000</intProp>
        <intProp name="ThreadGroup.ramp_time">60</intProp>
        <boolProp name="ThreadGroup.same_user_on_next_iteration">false</boolProp>
        <stringProp name="ThreadGroup.on_sample_error">continue</stringProp>
        <elementProp name="ThreadGroup.main_controller" elementType="LoopController">
          <boolProp name="LoopController.continue_forever">false</boolProp>
          <intProp name="LoopController.loops">100</intProp>
        </elementProp>
      </ThreadGroup>
    </hashTree>
  </hashTree>
</jmeterTestPlan>
```

### Gatling Scenario
```scala
import io.gatling.core.Predef._
import io.gatling.http.Predef._
import scala.concurrent.duration._

class BiomedilabApiLoadTest extends Simulation {
  
  val httpProtocol = http
    .baseUrl("https://api.biomedilab.co.id")
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")
    .userAgentHeader("Gatling")
  
  val authHeaders = Map(
    "Authorization" -> "Bearer ${access_token}"
  )
  
  val loginScenario = scenario("Login Flow")
    .exec(http("Login Request")
      .post("/api/v1/auth/login")
      .body(StringBody("""{"username":"loadtest","password":"test123"}"""))
      .check(jsonPath("$.data.accessToken").saveAs("access_token")))
    .pause(1)
    .exec(http("Get Profile")
      .get("/api/v1/users/profile")
      .headers(authHeaders)
      .check(status.is(200)))
  
  val apiScenario = scenario("API Operations")
    .exec(http("List Users")
      .get("/api/v1/users?page=0&size=20")
      .headers(authHeaders)
      .check(status.is(200)))
    .pause(2)
    .exec(http("Get User Details")
      .get("/api/v1/users/${userId}")
      .headers(authHeaders)
      .check(status.is(200)))
  
  setUp(
    loginScenario.inject(
      rampUsers(100) during (30 seconds),
      constantUsersPerSec(20) during (60 seconds)
    ),
    apiScenario.inject(
      rampUsers(500) during (60 seconds),
      constantUsersPerSec(100) during (120 seconds)
    )
  ).protocols(httpProtocol)
   .assertions(
     global.responseTime.max.lt(1000),
     global.successfulRequests.percent.gt(99)
   )
}
```

## Performance Troubleshooting

### Slow Query Detection
```java
@Component
public class SlowQueryDetector {
    
    @EventListener
    public void handleSlowQuery(SlowQueryEvent event) {
        if (event.getDuration() > 1000) { // 1 second
            log.warn("Slow query detected: {} took {}ms", 
                event.getQuery(), event.getDuration());
            
            // Send alert
            alertService.sendSlowQueryAlert(event);
            
            // Log to monitoring system
            monitoringService.recordSlowQuery(event);
        }
    }
}

@Aspect
@Component
public class QueryPerformanceAspect {
    
    @Around("@annotation(org.springframework.data.jpa.repository.Query)")
    public Object measureQueryTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            
            if (duration > 100) { // 100ms threshold
                applicationEventPublisher.publishEvent(
                    new SlowQueryEvent(joinPoint.getSignature().toString(), duration));
            }
        }
    }
}
```

### Memory Leak Detection
```java
@Component
@Slf4j
public class MemoryLeakDetector {
    
    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void checkMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        
        double usagePercentage = (double) heapUsage.getUsed() / heapUsage.getMax() * 100;
        
        if (usagePercentage > 90) {
            log.error("High memory usage detected: {}%", usagePercentage);
            
            // Trigger heap dump
            triggerHeapDump();
            
            // Alert operations team
            alertService.sendMemoryAlert(usagePercentage);
        }
    }
    
    private void triggerHeapDump() {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            HotSpotDiagnosticMXBean mxBean = ManagementFactory.newPlatformMXBeanProxy(
                server, "com.sun.management:type=HotSpotDiagnostic", 
                HotSpotDiagnosticMXBean.class);
            
            String fileName = "/app/dumps/heap_" + System.currentTimeMillis() + ".hprof";
            mxBean.dumpHeap(fileName, true);
            
            log.info("Heap dump created: {}", fileName);
        } catch (Exception e) {
            log.error("Failed to create heap dump", e);
        }
    }
}
```

### Performance Test Automation
```groovy
// Jenkinsfile
pipeline {
    agent any
    
    stages {
        stage('Performance Test') {
            steps {
                script {
                    sh 'mvn clean compile gatling:test'
                    
                    // Analyze results
                    def results = readFile('target/gatling/results/*/js/stats.json')
                    def stats = readJSON text: results
                    
                    // Check performance criteria
                    if (stats.stats.allRequests.meanResponseTime > 100) {
                        error "Mean response time ${stats.stats.allRequests.meanResponseTime}ms exceeds threshold"
                    }
                    
                    if (stats.stats.allRequests.percentiles4 > 1000) {
                        error "99th percentile ${stats.stats.allRequests.percentiles4}ms exceeds threshold"
                    }
                }
            }
        }
    }
    
    post {
        always {
            publishHTML([
                allowMissing: false,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'target/gatling',
                reportFiles: '*/index.html',
                reportName: 'Gatling Report'
            ])
        }
    }
}
```

---

**Version**: 1.0.0  
**Last Updated**: November 2024  
**Performance Team Contact**: performance@biomedilab.co.id 