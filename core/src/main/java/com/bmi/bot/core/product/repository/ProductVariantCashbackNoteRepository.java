package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariantCashbackNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantCashbackNoteRepository extends JpaRepository<ProductVariantCashbackNote, String>, JpaSpecificationExecutor<ProductVariantCashbackNote> {
    long deleteByVariant_Id(String variantId);
}


