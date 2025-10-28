package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantBenefitRepository extends JpaRepository<ProductVariantBenefit, String>, JpaSpecificationExecutor<ProductVariantBenefit> {
    long deleteByVariant_Id(String variantId);
}


