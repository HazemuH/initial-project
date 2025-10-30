package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.GeoZip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GeoZipRepository extends JpaRepository<GeoZip, String>, JpaSpecificationExecutor<GeoZip> {
    Optional<GeoZip> findByCode(String code);
}




