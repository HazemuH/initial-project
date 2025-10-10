package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterEmergencyRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterEmergencyRelationRepository extends JpaRepository<MasterEmergencyRelation, String>, JpaSpecificationExecutor<MasterEmergencyRelation> {
}


