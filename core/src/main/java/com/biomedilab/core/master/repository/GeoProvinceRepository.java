package com.biomedilab.core.master.repository;

import com.biomedilab.core.master.entity.GeoProvince;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoProvinceRepository extends JpaRepository<GeoProvince, String>, JpaSpecificationExecutor<GeoProvince> {
}


