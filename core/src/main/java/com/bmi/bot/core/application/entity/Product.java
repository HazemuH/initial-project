package com.bmi.bot.core.application.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

/**
 * Product entity for BOT applications
 * Represents different banking products like Personal Loan (PL), Credit Card (CC), etc.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
public class Product extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @Column(name = "name", nullable = false, length = 128)
    private String name; // 'Personal Loan', 'Credit Card'
    
    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code; // 'PL', 'CC', 'HL', 'VL'
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "category", length = 64)
    private String category; // 'LOAN', 'CARD', 'INVESTMENT'
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "configuration", columnDefinition = "JSONB")
    private String configuration;
    /*
    Example configuration:
    {
      "min_amount": 5000000,
      "max_amount": 500000000,
      "terms": [12, 24, 36, 48, 60],
      "interest_rate_range": {"min": 8.5, "max": 15.0}
    }
    */
}
