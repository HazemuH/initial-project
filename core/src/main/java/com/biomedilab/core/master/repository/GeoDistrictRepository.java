package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.GeoDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoDistrictRepository extends JpaRepository<GeoDistrict, String>, JpaSpecificationExecutor<GeoDistrict> {
}


