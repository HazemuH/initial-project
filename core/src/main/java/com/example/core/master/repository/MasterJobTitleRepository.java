package com.example.core.master.repository;

import com.example.core.master.entity.MasterJobTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MasterJobTitleRepository extends JpaRepository<MasterJobTitle, String>, JpaSpecificationExecutor<MasterJobTitle> {
}


