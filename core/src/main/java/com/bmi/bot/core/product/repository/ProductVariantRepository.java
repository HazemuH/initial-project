package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String>, JpaSpecificationExecutor<ProductVariant> {
    @Query("select coalesce(max(v.sequence), -1) from ProductVariant v where v.productCategory.id = :categoryId")
    int maxSequenceByCategory(@Param("categoryId") String categoryId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update ProductVariant v set v.sequence = v.sequence + 1 where v.productCategory.id = :categoryId and v.sequence >= :from")
    int shiftUpFrom(@Param("categoryId") String categoryId, @Param("from") int from);

    // Single bulk update to move one variant to new position and shift others accordingly
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE product_variants pv\n" +
            "SET sequence = CASE\n" +
            "  WHEN pv.id = :variantId THEN :newPos\n" +
            "  WHEN pv.sequence BETWEEN :newPos AND :currentPos - 1 THEN pv.sequence + 1\n" +
            "  WHEN pv.sequence BETWEEN :currentPos + 1 AND :newPos THEN pv.sequence - 1\n" +
            "  ELSE pv.sequence\n" +
            "END\n" +
            "WHERE pv.product_category_id = :categoryId",
            nativeQuery = true)
    int moveWithinCategoryOneShot(@Param("categoryId") String categoryId,
                                  @Param("variantId") String variantId,
                                  @Param("currentPos") int currentPos,
                                  @Param("newPos") int newPos);
}
