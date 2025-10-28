package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantFeeDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantFeeDetailRepository extends JpaRepository<ProductVariantFeeDetail, String>, JpaSpecificationExecutor<ProductVariantFeeDetail> {
    long deleteByFee_Variant_Id(String variantId);
}


