package com.example.core.master.repository;

import com.example.core.master.entity.GeoCity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoCityRepository extends JpaRepository<GeoCity, String>, JpaSpecificationExecutor<GeoCity> {
}


