package com.bmi.bot.core.product.repository;

import com.bmi.bot.core.product.entity.ProductEligibilityStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductEligibilityStepRepository extends JpaRepository<ProductEligibilityStep, String> {

    @Modifying
    @Query("delete from ProductEligibilityStep s where s.config.id = :configId")
    void deleteByConfigId(@Param("configId") String configId);
}


