package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.Product;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Product management
 */
public interface ProductService {
    
    /**
     * Get all active products
     */
    List<Product> getAllActiveProducts();
    
    /**
     * Get products with pagination
     */
    Page<Product> getProducts(Pageable pageable);
    
    /**
     * Get products with criteria-based filtering and pagination
     */
    Page<Product> getProducts(Criteria criteria, Pageable pageable);
    
    /**
     * Get product by ID
     */
    Optional<Product> getProductById(String id);
    
    /**
     * Get product by code
     */
    Optional<Product> getProductByCode(String code);
    
    /**
     * Get products by category
     */
    List<Product> getProductsByCategory(String category);
    
    /**
     * Create new product
     */
    Product createProduct(Product product);
    
    /**
     * Update existing product
     */
    Product updateProduct(String id, Product product);
    
    /**
     * Delete product (soft delete)
     */
    void deleteProduct(String id);
    
    /**
     * Check if product code exists
     */
    boolean existsByCode(String code);
}
