package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.repository.ProductRepository;
import com.bmi.bot.core.application.service.ProductService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of ProductService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {
    
    private final ProductRepository productRepository;
    private final EntitySpecificationBuilder<Product> productSpecificationBuilder;
    
    @Override
    public List<Product> getAllActiveProducts() {
        log.debug("Getting all active products");
        return productRepository.findByIsActiveOrderByName(true);
    }
    
    @Override
    public Page<Product> getProducts(Pageable pageable) {
        log.debug("Getting products with pagination: {}", pageable);
        return productRepository.findAll(pageable);
    }
    
    @Override
    public Page<Product> getProducts(Criteria criteria, Pageable pageable) {
        log.debug("Getting products with criteria: {} and pagination: {}", criteria, pageable);
        return productRepository.findAll(criteria.toSpecification(productSpecificationBuilder), pageable);
    }
    
    @Override
    public Optional<Product> getProductById(String id) {
        log.debug("Getting product by ID: {}", id);
        return productRepository.findById(id);
    }
    
    @Override
    public Optional<Product> getProductByCode(String code) {
        log.debug("Getting product by code: {}", code);
        return productRepository.findByCode(code);
    }
    
    @Override
    public List<Product> getProductsByCategory(String category) {
        log.debug("Getting products by category: {}", category);
        return productRepository.findByCategoryAndIsActiveOrderByName(category, true);
    }
    
    @Override
    @Transactional
    public Product createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        
        if (productRepository.existsByCode(product.getCode())) {
            throw new IllegalArgumentException("Product code already exists: " + product.getCode());
        }
        
        return productRepository.save(product);
    }
    
    @Override
    @Transactional
    public Product updateProduct(String id, Product product) {
        log.info("Updating product: {}", id);
        
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        
        // Check code uniqueness if code is changed
        if (!existingProduct.getCode().equals(product.getCode()) && 
            productRepository.existsByCode(product.getCode())) {
            throw new IllegalArgumentException("Product code already exists: " + product.getCode());
        }
        
        // Update fields
        existingProduct.setName(product.getName());
        existingProduct.setCode(product.getCode());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setIsActive(product.getIsActive());
        existingProduct.setConfiguration(product.getConfiguration());
        
        return productRepository.save(existingProduct);
    }
    
    @Override
    @Transactional
    public void deleteProduct(String id) {
        log.info("Deleting product: {}", id);
        
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        
        // Soft delete
        product.setIsActive(false);
        productRepository.save(product);
    }
    
    @Override
    public boolean existsByCode(String code) {
        return productRepository.existsByCode(code);
    }
}
