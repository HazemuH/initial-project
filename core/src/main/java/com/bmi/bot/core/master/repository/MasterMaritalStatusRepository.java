package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterMaritalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterMaritalStatusRepository extends JpaRepository<MasterMaritalStatus, String>, JpaSpecificationExecutor<MasterMaritalStatus> {
}


