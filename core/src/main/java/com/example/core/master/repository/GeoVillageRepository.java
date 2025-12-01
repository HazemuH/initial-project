package com.example.core.master.repository;

import com.example.core.master.entity.GeoVillage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoVillageRepository extends JpaRepository<GeoVillage, String>, JpaSpecificationExecutor<GeoVillage> {
}


