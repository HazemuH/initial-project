package com.biomedilab.core.systemparam.repository;

import com.biomedilab.core.systemparam.entity.SystemParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemParameterRepository extends JpaRepository<SystemParameter, String>, JpaSpecificationExecutor<SystemParameter> {
    Optional<SystemParameter> findByKey(String key);
    boolean existsByKey(String key);
}


