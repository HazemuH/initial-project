package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String>, JpaSpecificationExecutor<ProductVariant> {
    ProductVariant findTopByProductCategory_IdOrderBySequenceDesc(String categoryId);

    List<ProductVariant> findByProductCategory_IdAndSequenceGreaterThanEqualOrderBySequenceAsc(String categoryId, int from);

    List<ProductVariant> findByProductCategory_IdAndSequenceBetweenOrderBySequenceAsc(String categoryId, int from, int to);
}
