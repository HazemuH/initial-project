package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterEducation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterEducationRepository extends JpaRepository<MasterEducation, String>, JpaSpecificationExecutor<MasterEducation> {
}


