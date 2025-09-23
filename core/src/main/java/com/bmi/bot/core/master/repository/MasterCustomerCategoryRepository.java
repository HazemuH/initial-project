package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterCustomerCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterCustomerCategoryRepository extends JpaRepository<MasterCustomerCategory, String>, JpaSpecificationExecutor<MasterCustomerCategory> {
}


