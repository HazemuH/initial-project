package com.example.core.master.repository;

import com.example.core.master.entity.MasterNationality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterNationalityRepository extends JpaRepository<MasterNationality, String>, JpaSpecificationExecutor<MasterNationality> {
}


