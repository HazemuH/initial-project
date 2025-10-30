package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.MasterJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterJobRepository extends JpaRepository<MasterJob, String>, JpaSpecificationExecutor<MasterJob> {
}


