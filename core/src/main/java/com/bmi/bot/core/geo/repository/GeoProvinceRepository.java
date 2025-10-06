package com.bmi.bot.core.geo.repository;

import com.bmi.bot.core.geo.entity.GeoProvince;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoProvinceRepository extends JpaRepository<GeoProvince, String>, JpaSpecificationExecutor<GeoProvince> {
}


