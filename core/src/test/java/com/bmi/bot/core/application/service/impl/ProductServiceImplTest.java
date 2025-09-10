package com.bmi.bot.core.application.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.repository.ProductRepository;
import com.bmi.bot.core.application.specification.ProductSpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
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
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Unit tests for ProductServiceImpl
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Implementation Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductSpecificationBuilder productSpecificationBuilder;

    @Mock
    private Criteria criteria;

    @Mock
    @SuppressWarnings("rawtypes")
    private Specification specification;

    @InjectMocks
    private ProductServiceImpl productService;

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
    @DisplayName("Should get all active products")
    void shouldGetAllActiveProducts() {
        // Given
        List<Product> activeProducts = Arrays.asList(product1, product2);
        given(productRepository.findByIsActiveOrderByName(true)).willReturn(activeProducts);

        // When
        List<Product> result = productService.getAllActiveProducts();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(product1, product2);
        verify(productRepository).findByIsActiveOrderByName(true);
    }

    @Test
    @DisplayName("Should get products with pagination")
    void shouldGetProductsWithPagination() {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        given(productRepository.findAll(pageable)).willReturn(productPage);

        // When
        Page<Product> result = productService.getProducts(pageable);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).containsExactly(product1, product2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(productRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should get products with criteria and pagination when criteria is provided")
    void shouldGetProductsWithCriteriaAndPagination() {
        // Given
        List<Product> products = Arrays.asList(product1);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);
        given(criteria.isEmpty()).willReturn(false);
        given(criteria.toSpecification(productSpecificationBuilder)).willReturn(specification);
        given(productRepository.findAll(specification, pageable)).willReturn(productPage);

        // When
        Page<Product> result = productService.getProducts(criteria, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent()).containsExactly(product1);
        verify(criteria).toSpecification(productSpecificationBuilder);
        verify(productRepository).findAll(specification, pageable);
        verify(productRepository, never()).findAll(pageable);
    }

    @Test
    @DisplayName("Should get products with pagination when criteria is null")
    void shouldGetProductsWithPaginationWhenCriteriaIsNull() {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        given(productRepository.findAll(pageable)).willReturn(productPage);

        // When
        Page<Product> result = productService.getProducts(null, pageable);

        // Then
        assertThat(result.getContent()).hasSize(2);
        verify(productRepository).findAll(pageable);
        verify(productRepository, never()).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Should get products with pagination when criteria is empty")
    void shouldGetProductsWithPaginationWhenCriteriaIsEmpty() {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        given(criteria.isEmpty()).willReturn(true);
        given(productRepository.findAll(pageable)).willReturn(productPage);

        // When
        Page<Product> result = productService.getProducts(criteria, pageable);

        // Then
        assertThat(result.getContent()).hasSize(2);
        verify(productRepository).findAll(pageable);
        verify(productRepository, never()).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Should get product by ID when exists")
    void shouldGetProductByIdWhenExists() {
        // Given
        String productId = "product-1";
        given(productRepository.findById(productId)).willReturn(Optional.of(product1));

        // When
        Optional<Product> result = productService.getProductById(productId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(product1);
        verify(productRepository).findById(productId);
    }

    @Test
    @DisplayName("Should return empty when product not found by ID")
    void shouldReturnEmptyWhenProductNotFoundById() {
        // Given
        String productId = "non-existent";
        given(productRepository.findById(productId)).willReturn(Optional.empty());

        // When
        Optional<Product> result = productService.getProductById(productId);

        // Then
        assertThat(result).isEmpty();
        verify(productRepository).findById(productId);
    }

    @Test
    @DisplayName("Should get product by code when exists")
    void shouldGetProductByCodeWhenExists() {
        // Given
        String productCode = "PL";
        given(productRepository.findByCode(productCode)).willReturn(Optional.of(product1));

        // When
        Optional<Product> result = productService.getProductByCode(productCode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(product1);
        verify(productRepository).findByCode(productCode);
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        // Given
        Product newProduct = new Product();
        newProduct.setName("Mortgage Loan");
        newProduct.setCode("ML");
        given(productRepository.save(newProduct)).willReturn(newProduct);

        // When
        Product result = productService.createProduct(newProduct);

        // Then
        assertThat(result).isEqualTo(newProduct);
        verify(productRepository).save(newProduct);
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        // Given
        String productId = "product-1";
        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Personal Loan");
        updatedProduct.setCode("UPL");
        
        given(productRepository.findById(productId)).willReturn(Optional.of(product1));
        given(productRepository.save(any(Product.class))).willReturn(product1);

        // When
        Product result = productService.updateProduct(productId, updatedProduct);

        // Then
        assertThat(result).isEqualTo(product1);
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent product")
    void shouldThrowExceptionWhenUpdatingNonExistentProduct() {
        // Given
        String productId = "non-existent";
        Product updatedProduct = new Product();
        given(productRepository.findById(productId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.updateProduct(productId, updatedProduct))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Product not found");
        
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should delete product by setting inactive")
    void shouldDeleteProductBySettingInactive() {
        // Given
        String productId = "product-1";
        given(productRepository.findById(productId)).willReturn(Optional.of(product1));

        // When
        productService.deleteProduct(productId);

        // Then
        assertThat(product1.getIsActive()).isFalse();
        verify(productRepository).findById(productId);
        verify(productRepository).save(product1);
    }

    @Test
    @DisplayName("Should check if product exists by code")
    void shouldCheckIfProductExistsByCode() {
        // Given
        String productCode = "PL";
        given(productRepository.existsByCode(productCode)).willReturn(true);

        // When
        boolean result = productService.existsByCode(productCode);

        // Then
        assertThat(result).isTrue();
        verify(productRepository).existsByCode(productCode);
    }
}
