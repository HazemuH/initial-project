package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductEligibilityConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductEligibilityConfigRepository extends JpaRepository<ProductEligibilityConfig, String>, JpaSpecificationExecutor<ProductEligibilityConfig> {
    Optional<ProductEligibilityConfig> findByProductCategory_Id(String productCategoryId);
}
