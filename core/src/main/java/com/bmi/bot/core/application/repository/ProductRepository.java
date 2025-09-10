package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Product entity
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    
    /**
     * Find product by code (PL, CC, etc.)
     */
    Optional<Product> findByCode(String code);
    
    /**
     * Find all active products
     */
    List<Product> findByIsActiveOrderByName(Boolean isActive);
    
    /**
     * Find products by category and active status
     */
    List<Product> findByCategoryAndIsActiveOrderByName(String category, Boolean isActive);
    
    /**
     * Check if product code exists
     */
    boolean existsByCode(String code);
}
