package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.MasterDataSource;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for Master Data management
 */
public interface MasterDataService {
    
    /**
     * Get all active master data sources
     */
    List<MasterDataSource> getAllActiveSources();
    
    /**
     * Get master data source by name
     */
    Optional<MasterDataSource> getSourceByName(String sourceName);
    
    /**
     * Get dropdown data from master data source
     */
    List<Map<String, Object>> getMasterData(String sourceName, Map<String, String> params);
    
    /**
     * Create new master data source
     */
    MasterDataSource createSource(MasterDataSource source);
    
    /**
     * Update existing master data source
     */
    MasterDataSource updateSource(String id, MasterDataSource source);
    
    /**
     * Delete master data source
     */
    void deleteSource(String id);
    
    /**
     * Refresh source cache
     */
    void refreshSourceCache(String sourceName);
    
    /**
     * Check if source name exists
     */
    boolean existsBySourceName(String sourceName);
}
