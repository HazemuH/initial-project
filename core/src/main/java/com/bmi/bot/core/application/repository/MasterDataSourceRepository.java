package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.MasterDataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for MasterDataSource entity
 */
@Repository
public interface MasterDataSourceRepository extends JpaRepository<MasterDataSource, String>, JpaSpecificationExecutor<MasterDataSource> {
    
    /**
     * Find master data source by name
     */
    Optional<MasterDataSource> findBySourceName(String sourceName);
    
    /**
     * Find all active master data sources
     */
    List<MasterDataSource> findByIsActiveOrderBySourceName(Boolean isActive);
    
    /**
     * Find master data sources with caching enabled
     */
    List<MasterDataSource> findByIsActiveAndCacheEnabledOrderBySourceName(Boolean isActive, Boolean cacheEnabled);
    
    /**
     * Check if source name exists
     */
    boolean existsBySourceName(String sourceName);
}
