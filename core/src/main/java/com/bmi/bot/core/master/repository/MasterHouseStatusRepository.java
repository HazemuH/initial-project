package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterHouseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterHouseStatusRepository extends JpaRepository<MasterHouseStatus, String>, JpaSpecificationExecutor<MasterHouseStatus> {
}


