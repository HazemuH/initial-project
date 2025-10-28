package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantFeeRepository extends JpaRepository<ProductVariantFee, String>, JpaSpecificationExecutor<ProductVariantFee> {
    long deleteByVariant_Id(String variantId);
}


