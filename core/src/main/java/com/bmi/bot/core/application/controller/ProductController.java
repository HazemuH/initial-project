package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.dto.ProductDto;
import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.mapper.ApplicationMapper;
import com.bmi.bot.core.application.service.ProductService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Product management
 * Manages banking products like Personal Loan (PL), Credit Card (CC), etc.
 * Following gateway controller patterns
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "APIs for managing banking products")
public class ProductController {
    
    private final ProductService productService;
    private final ResponseService responseService;
    private final ApplicationMapper applicationMapper;
    private final com.bmi.bot.core.application.service.FieldPolicyResolver fieldPolicyResolver;
    
    @GetMapping
    @Operation(summary = "Get all products with pagination and filtering")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Page<Product>>> getAllProducts(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting products with criteria: {} and pagination: {}", criteria, pageable);
        Page<Product> products = productService.getProducts(criteria, pageable);
        return responseService.toResponse(responseService.success(products, "Products retrieved successfully"));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get all active products")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<List<Product>>> getActiveProducts() {
        log.info("Getting all active products");
        List<Product> products = productService.getAllActiveProducts();
        return responseService.toResponse(responseService.success(products, "Active products retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable String id) {
        log.info("Getting product by ID: {}", id);
        Product product = productService.getProductById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        return responseService.toResponse(responseService.success(product, "Product retrieved successfully"));
    }
    
    @GetMapping("/code/{code}")
    @Operation(summary = "Get product by code")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Product>> getProductByCode(@PathVariable String code) {
        log.info("Getting product by code: {}", code);
        Product product = productService.getProductByCode(code)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + code));
        return responseService.toResponse(responseService.success(product, "Product retrieved successfully"));
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(@PathVariable String category) {
        log.info("Getting products by category: {}", category);
        List<Product> products = productService.getProductsByCategory(category);
        return responseService.toResponse(responseService.success(products, "Products retrieved successfully"));
    }
    
    @PostMapping
    @Operation(summary = "Create new product")
    @PreAuthorize("hasPermission('PRODUCT', 'CREATE')")
    public ResponseEntity<ApiResponse<Product>> createProduct(@Valid @RequestBody Product product) {
        log.info("Creating new product: {}", product.getName());
        Product createdProduct = productService.createProduct(product);
        return responseService.toResponse(responseService.success(createdProduct, "Product created successfully"));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update existing product")
    @PreAuthorize("hasPermission('PRODUCT', 'UPDATE')")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable String id, 
            @Valid @RequestBody Product product) {
        log.info("Updating product: {}", id);
        Product updatedProduct = productService.updateProduct(id, product);
        return responseService.toResponse(responseService.success(updatedProduct, "Product updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product (soft delete)")
    @PreAuthorize("hasPermission('PRODUCT', 'DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id) {
        log.info("Deleting product: {}", id);
        productService.deleteProduct(id);
        return responseService.toResponse(responseService.success(null, "Product deleted successfully"));
    }
    
    @GetMapping("/exists/code/{code}")
    @Operation(summary = "Check if product code exists")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Boolean>> existsByCode(@PathVariable String code) {
        log.info("Checking if product code exists: {}", code);
        boolean exists = productService.existsByCode(code);
        return responseService.toResponse(responseService.success(exists, "Check completed"));
    }
    
    // Frontend-Optimized Endpoints
    
    @GetMapping("/details")
    @Operation(summary = "Get all products with complete details for frontend rendering")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> getProductsWithDetails(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting products with complete details - criteria: {} pagination: {}", criteria, pageable);
        Page<Product> products = productService.getProducts(criteria, pageable);
        Page<ProductDto> productDtos = products.map(applicationMapper::toProductDto);
        return responseService.toResponse(responseService.success(productDtos, "Products with details retrieved successfully"));
    }
    
    @GetMapping("/{id}/details")
    @Operation(summary = "Get product by ID with complete details for frontend rendering")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<ProductDto>> getProductDetails(@PathVariable String id) {
        log.info("Getting product details by ID: {}", id);
        Product product = productService.getProductById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        ProductDto productDto = applicationMapper.toProductDto(product);
        return responseService.toResponse(responseService.success(productDto, "Product details retrieved successfully"));
    }
    
    @GetMapping("/active/details")
    @Operation(summary = "Get all active products with complete details for frontend rendering")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getActiveProductsWithDetails() {
        log.info("Getting all active products with complete details");
        List<Product> products = productService.getAllActiveProducts();
        List<ProductDto> productDtos = products.stream()
            .map(applicationMapper::toProductDto)
            .toList();
        return responseService.toResponse(responseService.success(productDtos, "Active products with details retrieved successfully"));
    }

    @GetMapping("/{id}/fields/policies")
    @Operation(summary = "Get merged field policies for product")
    @PreAuthorize("hasPermission('PRODUCT', 'READ')")
    public ResponseEntity<ApiResponse<Map<String, com.bmi.bot.core.application.service.FieldPolicyResolver.EffectiveFieldPolicy>>> getFieldPolicies(
            @PathVariable String id) {
        Map<String, com.bmi.bot.core.application.service.FieldPolicyResolver.EffectiveFieldPolicy> policies = fieldPolicyResolver.resolvePoliciesByProduct(id);
        return responseService.toResponse(responseService.success(policies, "Field policies resolved"));
    }
}