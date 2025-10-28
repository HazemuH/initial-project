package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantCashback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantCashbackRepository extends JpaRepository<ProductVariantCashback, String>, JpaSpecificationExecutor<ProductVariantCashback> {
    long deleteByVariant_Id(String variantId);
}


