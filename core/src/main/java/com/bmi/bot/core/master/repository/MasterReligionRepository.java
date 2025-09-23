package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterReligion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterReligionRepository extends JpaRepository<MasterReligion, String>, JpaSpecificationExecutor<MasterReligion> {
}


