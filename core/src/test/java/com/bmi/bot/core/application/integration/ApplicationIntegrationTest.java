package com.bmi.bot.core.application.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.entity.Product;
import com.bmi.bot.core.application.repository.ApplicationRepository;
import com.bmi.bot.core.application.repository.FieldMasterRepository;
import com.bmi.bot.core.application.repository.ProductRepository;
import com.bmi.bot.core.application.service.ApplicationService;
import com.bmi.bot.core.application.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Integration tests for the BOT application system
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@Transactional
@DisplayName("Application Integration Tests")
class ApplicationIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FieldMasterRepository fieldMasterRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    private Product personalLoanProduct;
    private FieldMaster fullNameField;

    @BeforeEach
    void setUp() {
        // Create and save a product
        personalLoanProduct = new Product();
        personalLoanProduct.setName("Personal Loan");
        personalLoanProduct.setCode("PL");
        personalLoanProduct.setDescription("Personal loan for individuals");
        personalLoanProduct.setCategory("LOAN");
        personalLoanProduct.setIsActive(true);
        personalLoanProduct = productRepository.save(personalLoanProduct);

        // Create and save a field master
        fullNameField = new FieldMaster();
        fullNameField.setProduct(personalLoanProduct);
        fullNameField.setFieldName("fullName");
        fullNameField.setFieldType(FieldMaster.FieldType.TEXT);
        fullNameField.setFieldCategory("personal_info");
        fullNameField.setDescription("Customer full name");
        fullNameField.setIsMandatory(true);
        fullNameField.setCustomerStepNumber(1);
        fullNameField.setCustomerDisplayOrder(10);
        fullNameField.setCustomerSection("basic_info");
        fullNameField.setCustomerVisible(true);
        fullNameField.setAdminStepNumber(1);
        fullNameField.setAdminDisplayOrder(5);
        fullNameField.setAdminSection("verification");
        fullNameField.setAdminVisible(true);
        fullNameField.setAdminCanRevise(true);
        fullNameField.setIsSensitiveData(false);
        fullNameField.setSensitivityLevel(FieldMaster.SensitivityLevel.INTERNAL);
        fullNameField = fieldMasterRepository.save(fullNameField);
    }

    @Test
    @DisplayName("Should create and retrieve product successfully")
    void shouldCreateAndRetrieveProductSuccessfully() {
        // When
        Optional<Product> retrieved = productService.getProductById(personalLoanProduct.getId());

        // Then
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo("Personal Loan");
        assertThat(retrieved.get().getCode()).isEqualTo("PL");
        assertThat(retrieved.get().getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Should find active products")
    void shouldFindActiveProducts() {
        // When
        List<Product> activeProducts = productService.getAllActiveProducts();

        // Then
        assertThat(activeProducts).isNotEmpty();
        assertThat(activeProducts).anyMatch(p -> p.getCode().equals("PL"));
    }

    @Test
    @DisplayName("Should create application with field master relationship")
    void shouldCreateApplicationWithFieldMasterRelationship() {
        // Given
        Application application = new Application();
        application.setProduct(personalLoanProduct);
        application.setApplicationNumber("PL-12345678");
        application.setApplicantId("customer-1");
        application.setStatus(Application.ApplicationStatus.DRAFT);
        application.setReviewLevel(Application.ReviewLevel.NONE);
        application.setPriority(Application.Priority.NORMAL);

        // When
        Application savedApplication = applicationRepository.save(application);

        // Then
        assertThat(savedApplication.getId()).isNotNull();
        assertThat(savedApplication.getProduct().getId()).isEqualTo(personalLoanProduct.getId());
        assertThat(savedApplication.getApplicationNumber()).isEqualTo("PL-12345678");
        assertThat(savedApplication.getStatus()).isEqualTo(Application.ApplicationStatus.DRAFT);
    }

    @Test
    @DisplayName("Should generate unique application number")
    void shouldGenerateUniqueApplicationNumber() {
        // When
        String applicationNumber1 = applicationService.generateApplicationNumber("PL");
        String applicationNumber2 = applicationService.generateApplicationNumber("PL");

        // Then
        assertThat(applicationNumber1).isNotEqualTo(applicationNumber2);
        assertThat(applicationNumber1).startsWith("PL-");
        assertThat(applicationNumber2).startsWith("PL-");
        assertThat(applicationNumber1).hasSize(11); // PL- + 8 digits
        assertThat(applicationNumber2).hasSize(11);
    }

    @Test
    @DisplayName("Should handle product code checking")
    void shouldHandleProductCodeChecking() {
        // When
        boolean existsPL = productService.existsByCode("PL");
        boolean existsCC = productService.existsByCode("CC");

        // Then
        assertThat(existsPL).isTrue();
        assertThat(existsCC).isFalse();
    }

    @Test
    @DisplayName("Should handle field master queries by product")
    void shouldHandleFieldMasterQueriesByProduct() {
        // When
        List<FieldMaster> customerFields = fieldMasterRepository
            .findByProductIdAndCustomerStepNumberAndCustomerVisibleOrderByCustomerDisplayOrder(
                personalLoanProduct.getId(), 1, true);

        List<FieldMaster> adminFields = fieldMasterRepository
            .findByProductIdAndAdminStepNumberAndAdminVisibleOrderByAdminDisplayOrder(
                personalLoanProduct.getId(), 1, true);

        // Then
        assertThat(customerFields).hasSize(1);
        assertThat(customerFields.get(0).getFieldName()).isEqualTo("fullName");
        
        assertThat(adminFields).hasSize(1);
        assertThat(adminFields.get(0).getFieldName()).isEqualTo("fullName");
    }

    @Test
    @DisplayName("Should soft delete product by setting inactive")
    void shouldSoftDeleteProductBySettingInactive() {
        // Given
        String productId = personalLoanProduct.getId();
        assertThat(personalLoanProduct.getIsActive()).isTrue();

        // When
        productService.deleteProduct(productId);

        // Then
        Optional<Product> retrieved = productService.getProductById(productId);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getIsActive()).isFalse();
        
        // Should not appear in active products list
        List<Product> activeProducts = productService.getAllActiveProducts();
        assertThat(activeProducts).noneMatch(p -> p.getId().equals(productId));
    }
}
