package com.bmi.bot.core.application.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.service.ProductService;
import com.bmi.common.web.service.ResponseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Simple unit tests for ProductController focusing on business logic
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductController Simple Tests")
class SimpleProductControllerTest {

    @Mock
    private ProductService productService;

    @Mock
    private ResponseService responseService;

    @InjectMocks
    private ProductController productController;

    private Product product1;
    private Product product2;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        product1 = new Product();
        product1.setId("product-1");
        product1.setName("Personal Loan");
        product1.setCode("PL");
        product1.setIsActive(true);

        product2 = new Product();
        product2.setId("product-2");
        product2.setName("Credit Card");
        product2.setCode("CC");
        product2.setIsActive(true);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Should delegate to service when getting all products")
    void shouldDelegateToServiceWhenGettingAllProducts() {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        given(productService.getProducts(any(), any(Pageable.class))).willReturn(productPage);

        // When
        productController.getAllProducts(null, pageable);

        // Then
        verify(productService).getProducts(any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should delegate to service when getting active products")
    void shouldDelegateToServiceWhenGettingActiveProducts() {
        // Given
        List<Product> activeProducts = Arrays.asList(product1, product2);
        given(productService.getAllActiveProducts()).willReturn(activeProducts);

        // When
        productController.getActiveProducts();

        // Then
        verify(productService).getAllActiveProducts();
    }

    @Test
    @DisplayName("Should delegate to service when getting product by ID")
    void shouldDelegateToServiceWhenGettingProductById() {
        // Given
        String productId = "product-1";
        given(productService.getProductById(productId)).willReturn(Optional.of(product1));

        // When
        productController.getProductById(productId);

        // Then
        verify(productService).getProductById(productId);
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        String productId = "non-existent";
        given(productService.getProductById(productId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productController.getProductById(productId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Product not found");
        
        verify(productService).getProductById(productId);
    }

    @Test
    @DisplayName("Should delegate to service when creating product")
    void shouldDelegateToServiceWhenCreatingProduct() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("Mortgage Loan");
        newProduct.setCode("ML");
        given(productService.createProduct(newProduct)).willReturn(newProduct);

        // When
        productController.createProduct(newProduct);

        // Then
        verify(productService).createProduct(newProduct);
    }

    @Test
    @DisplayName("Should delegate to service when updating product")
    void shouldDelegateToServiceWhenUpdatingProduct() {
        // Given
        String productId = "product-1";
        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Personal Loan");
        given(productService.updateProduct(productId, updatedProduct)).willReturn(product1);

        // When
        productController.updateProduct(productId, updatedProduct);

        // Then
        verify(productService).updateProduct(productId, updatedProduct);
    }

    @Test
    @DisplayName("Should delegate to service when deleting product")
    void shouldDelegateToServiceWhenDeletingProduct() {
        // Given
        String productId = "product-1";

        // When
        productController.deleteProduct(productId);

        // Then
        verify(productService).deleteProduct(productId);
    }

    @Test
    @DisplayName("Should delegate to service when checking if product code exists")
    void shouldDelegateToServiceWhenCheckingProductCodeExists() {
        // Given
        String productCode = "PL";
        given(productService.existsByCode(productCode)).willReturn(true);

        // When
        productController.existsByCode(productCode);

        // Then
        verify(productService).existsByCode(productCode);
    }
}
