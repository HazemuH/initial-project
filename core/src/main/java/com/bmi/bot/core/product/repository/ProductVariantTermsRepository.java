package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantTerms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductVariantTermsRepository extends JpaRepository<ProductVariantTerms, String> {
    Optional<ProductVariantTerms> findByVariant_Id(String variantId);
}


