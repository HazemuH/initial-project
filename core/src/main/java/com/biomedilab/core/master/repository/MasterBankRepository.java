package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.MasterBank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterBankRepository extends JpaRepository<MasterBank, String>, JpaSpecificationExecutor<MasterBank> {
}


