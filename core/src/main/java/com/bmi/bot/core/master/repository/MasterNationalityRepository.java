package com.bmi.bot.core.master.repository;

import com.bmi.bot.core.master.entity.MasterNationality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterNationalityRepository extends JpaRepository<MasterNationality, String>, JpaSpecificationExecutor<MasterNationality> {
}


