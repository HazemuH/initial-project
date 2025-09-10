package com.bmi.bot.core.application.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

/**
 * Master Data Source entity for dropdown field data
 * Manages external endpoints for dynamic form field options
 */
@Entity
@Table(name = "master_data_sources")
@Getter
@Setter
public class MasterDataSource extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @Column(name = "source_name", nullable = false, length = 128)
    private String sourceName; // 'loan_purpose', 'employment_type', 'banks'
    
    @Column(name = "source_description", columnDefinition = "TEXT")
    private String sourceDescription;
    
    @Column(name = "endpoint_url", nullable = false, length = 512)
    private String endpointUrl; // '/api/v1/master/loan-purposes'
    
    @Enumerated(EnumType.STRING)
    @Column(name = "endpoint_method", nullable = false)
    private EndpointMethod endpointMethod = EndpointMethod.GET;
    
    @Column(name = "request_config", columnDefinition = "JSONB")
    private String requestConfig;
    /*
    Example request_config:
    {
      "headers": {"Content-Type": "application/json"},
      "query_params": {"product_type": "${product_code}", "is_active": true},
      "timeout_ms": 5000
    }
    */
    
    @Column(name = "response_mapping", columnDefinition = "JSONB")
    private String responseMapping;
    /*
    Example response_mapping:
    {
      "data_path": "data",
      "value_field": "code",
      "label_field": "displayName",
      "description_field": "description",
      "metadata_fields": ["category", "maxAmount"]
    }
    */
    
    @Column(name = "cache_enabled", nullable = false)
    private Boolean cacheEnabled = true;
    
    @Column(name = "cache_duration_minutes", nullable = false)
    private Integer cacheDurationMinutes = 60;
    
    @Column(name = "fallback_data", columnDefinition = "JSONB")
    private String fallbackData;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "last_sync_at")
    private java.time.LocalDateTime lastSyncAt;
    
    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;
    
    public enum EndpointMethod {
        GET, POST
    }
}
