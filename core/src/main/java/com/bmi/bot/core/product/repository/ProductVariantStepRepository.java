package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantStepRepository extends JpaRepository<ProductVariantStep, String> {
}
