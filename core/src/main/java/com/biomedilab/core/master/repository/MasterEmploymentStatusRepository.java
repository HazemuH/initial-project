package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.MasterEmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterEmploymentStatusRepository extends JpaRepository<MasterEmploymentStatus, String>, JpaSpecificationExecutor<MasterEmploymentStatus> {
}


