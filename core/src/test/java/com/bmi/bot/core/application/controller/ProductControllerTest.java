package com.bmi.bot.core.application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bmi.bot.core.application.dto.ProductDto;
import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.mapper.ApplicationMapper;
import com.bmi.bot.core.application.service.ProductService;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Unit tests for ProductController
 */
@WebMvcTest(ProductController.class)
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @MockBean
    private ResponseService responseService;

    @MockBean
    private ApplicationMapper applicationMapper;

    private Product product1;
    private Product product2;
    private ProductDto productDto1;
    private ProductDto productDto2;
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

        productDto1 = ProductDto.builder()
            .id("product-1")
            .name("Personal Loan")
            .code("PL")
            .isActive(true)
            .build();

        productDto2 = ProductDto.builder()
            .id("product-2")
            .name("Credit Card")
            .code("CC")
            .isActive(true)
            .build();

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Should get all products with pagination")
    @WithMockUser(authorities = "PRODUCT:READ")
    void shouldGetAllProductsWithPagination() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        ApiResponse<Page<Product>> apiResponse = ApiResponse.<Page<Product>>builder()
            .success(true)
            .data(productPage)
            .message("Products retrieved successfully")
            .build();
        ResponseEntity<ApiResponse<Page<Product>>> responseEntity = ResponseEntity.ok(apiResponse);

        given(productService.getProducts(any(Criteria.class), any(Pageable.class))).willReturn(productPage);
        given(responseService.success(any(Page.class), any(String.class))).willReturn(apiResponse);
        given(responseService.toResponse(any(ApiResponse.class))).willReturn(responseEntity);

        // When & Then
        mockMvc.perform(get("/api/v1/products")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Products retrieved successfully"))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(2));

        verify(productService).getProducts(any(Criteria.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should get active products")
    @WithMockUser(authorities = "PRODUCT:READ")
    void shouldGetActiveProducts() throws Exception {
        // Given
        List<Product> activeProducts = Arrays.asList(product1, product2);
        ApiResponse<List<Product>> apiResponse = ApiResponse.<List<Product>>builder()
            .success(true)
            .data(activeProducts)
            .message("Active products retrieved successfully")
            .build();
        ResponseEntity<ApiResponse<List<Product>>> responseEntity = ResponseEntity.ok(apiResponse);

        given(productService.getAllActiveProducts()).willReturn(activeProducts);
        given(responseService.success(any(List.class), any(String.class))).willReturn(apiResponse);
        given(responseService.toResponse(any(ApiResponse.class))).willReturn(responseEntity);

        // When & Then
        mockMvc.perform(get("/api/v1/products/active")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Active products retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));

        verify(productService).getAllActiveProducts();
    }

    @Test
    @DisplayName("Should get product by ID")
    @WithMockUser(authorities = "PRODUCT:READ")
    void shouldGetProductById() throws Exception {
        // Given
        String productId = "product-1";
        ApiResponse<Product> apiResponse = ApiResponse.<Product>builder()
            .success(true)
            .data(product1)
            .message("Product retrieved successfully")
            .build();
        ResponseEntity<ApiResponse<Product>> responseEntity = ResponseEntity.ok(apiResponse);

        given(productService.getProductById(productId)).willReturn(Optional.of(product1));
        given(responseService.success(any(Product.class), any(String.class))).willReturn(apiResponse);
        given(responseService.toResponse(any(ApiResponse.class))).willReturn(responseEntity);

        // When & Then
        mockMvc.perform(get("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Product retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(productId))
                .andExpect(jsonPath("$.data.name").value("Personal Loan"));

        verify(productService).getProductById(productId);
    }

    @Test
    @DisplayName("Should get products with details")
    @WithMockUser(authorities = "PRODUCT:READ")
    void shouldGetProductsWithDetails() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product1, product2);
        Page<Product> productPage = new PageImpl<>(products, pageable, 2);
        List<ProductDto> productDtos = Arrays.asList(productDto1, productDto2);
        Page<ProductDto> productDtoPage = new PageImpl<>(productDtos, pageable, 2);
        
        ApiResponse<Page<ProductDto>> apiResponse = ApiResponse.<Page<ProductDto>>builder()
            .success(true)
            .data(productDtoPage)
            .message("Products with details retrieved successfully")
            .build();
        ResponseEntity<ApiResponse<Page<ProductDto>>> responseEntity = ResponseEntity.ok(apiResponse);

        given(productService.getProducts(any(Criteria.class), any(Pageable.class))).willReturn(productPage);
        given(applicationMapper.toProductDto(product1)).willReturn(productDto1);
        given(applicationMapper.toProductDto(product2)).willReturn(productDto2);
        given(responseService.success(any(Page.class), any(String.class))).willReturn(apiResponse);
        given(responseService.toResponse(any(ApiResponse.class))).willReturn(responseEntity);

        // When & Then
        mockMvc.perform(get("/api/v1/products/details")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Products with details retrieved successfully"))
                .andExpect(jsonPath("$.data.content").isArray());

        verify(productService).getProducts(any(Criteria.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should create product")
    @WithMockUser(authorities = "PRODUCT:CREATE")
    void shouldCreateProduct() throws Exception {
        // Given
        Product newProduct = new Product();
        newProduct.setName("Mortgage Loan");
        newProduct.setCode("ML");
        
        Product createdProduct = new Product();
        createdProduct.setId("product-3");
        createdProduct.setName("Mortgage Loan");
        createdProduct.setCode("ML");
        
        ApiResponse<Product> apiResponse = ApiResponse.<Product>builder()
            .success(true)
            .data(createdProduct)
            .message("Product created successfully")
            .build();
        ResponseEntity<ApiResponse<Product>> responseEntity = ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);

        given(productService.createProduct(any(Product.class))).willReturn(createdProduct);
        given(responseService.success(any(Product.class), any(String.class))).willReturn(apiResponse);
        given(responseService.toResponse(any(ApiResponse.class), eq(HttpStatus.CREATED))).willReturn(responseEntity);

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Product created successfully"))
                .andExpect(jsonPath("$.data.name").value("Mortgage Loan"))
                .andExpect(jsonPath("$.data.code").value("ML"));

        verify(productService).createProduct(any(Product.class));
    }

    @Test
    @DisplayName("Should return 403 when user lacks permission")
    @WithMockUser(authorities = "OTHER:READ")
    void shouldReturn403WhenUserLacksPermission() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 when user is not authenticated")
    void shouldReturn401WhenUserNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
