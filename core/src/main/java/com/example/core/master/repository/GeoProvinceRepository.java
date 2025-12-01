package com.example.core.master.repository;

import com.example.core.master.entity.GeoProvince;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoProvinceRepository extends JpaRepository<GeoProvince, String>, JpaSpecificationExecutor<GeoProvince> {
}


