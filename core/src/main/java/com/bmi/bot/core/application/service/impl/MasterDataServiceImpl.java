package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.MasterDataSource;
import com.bmi.bot.core.application.repository.MasterDataSourceRepository;
import com.bmi.bot.core.application.service.MasterDataService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of MasterDataService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MasterDataServiceImpl implements MasterDataService {
    
    private final MasterDataSourceRepository masterDataSourceRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Override
    public List<MasterDataSource> getAllActiveSources() {
        log.debug("Getting all active master data sources");
        return masterDataSourceRepository.findByIsActiveOrderBySourceName(true);
    }
    
    @Override
    public Optional<MasterDataSource> getSourceByName(String sourceName) {
        log.debug("Getting master data source by name: {}", sourceName);
        return masterDataSourceRepository.findBySourceName(sourceName);
    }
    
    @Override
    @Cacheable(value = "masterData", key = "#sourceName + '_' + #params.hashCode()")
    public List<Map<String, Object>> getMasterData(String sourceName, Map<String, String> params) {
        log.debug("Getting master data from source: {} with params: {}", sourceName, params);
        
        MasterDataSource source = getSourceByName(sourceName)
            .orElseThrow(() -> new IllegalArgumentException("Master data source not found: " + sourceName));
        
        if (!source.getIsActive()) {
            throw new IllegalArgumentException("Master data source is inactive: " + sourceName);
        }
        
        try {
            // Build URL with parameters
            String url = buildUrlWithParams(source.getEndpointUrl(), params);
            
            // Make HTTP request
            String response;
            if (source.getEndpointMethod() == MasterDataSource.EndpointMethod.GET) {
                response = restTemplate.getForObject(url, String.class);
            } else {
                response = restTemplate.postForObject(url, params, String.class);
            }
            
            // Parse response according to mapping configuration
            List<Map<String, Object>> result = parseResponse(response, source.getResponseMapping());
            
            // Update last sync time
            updateLastSyncTime(source.getId());
            
            return result;
            
        } catch (Exception e) {
            log.error("Error fetching master data from source: {} - {}", sourceName, e.getMessage());
            
            // Update error info
            updateLastError(source.getId(), e.getMessage());
            
            // Return fallback data if available
            if (source.getFallbackData() != null) {
                try {
                    return objectMapper.readValue(source.getFallbackData(), new TypeReference<List<Map<String, Object>>>() { });
                } catch (Exception ex) {
                    log.error("Error parsing fallback data for source: {}", sourceName, ex);
                }
            }
            
            return Collections.emptyList();
        }
    }
    
    @Override
    @Transactional
    public MasterDataSource createSource(MasterDataSource source) {
        log.info("Creating new master data source: {}", source.getSourceName());
        
        if (masterDataSourceRepository.existsBySourceName(source.getSourceName())) {
            throw new IllegalArgumentException("Master data source name already exists: " + source.getSourceName());
        }
        
        return masterDataSourceRepository.save(source);
    }
    
    @Override
    @Transactional
    public MasterDataSource updateSource(String id, MasterDataSource source) {
        log.info("Updating master data source: {}", id);
        
        MasterDataSource existingSource = masterDataSourceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Master data source not found: " + id));
        
        // Check name uniqueness if name is changed
        if (!existingSource.getSourceName().equals(source.getSourceName()) && 
            masterDataSourceRepository.existsBySourceName(source.getSourceName())) {
            throw new IllegalArgumentException("Master data source name already exists: " + source.getSourceName());
        }
        
        // Update fields
        existingSource.setSourceName(source.getSourceName());
        existingSource.setSourceDescription(source.getSourceDescription());
        existingSource.setEndpointUrl(source.getEndpointUrl());
        existingSource.setEndpointMethod(source.getEndpointMethod());
        existingSource.setRequestConfig(source.getRequestConfig());
        existingSource.setResponseMapping(source.getResponseMapping());
        existingSource.setCacheEnabled(source.getCacheEnabled());
        existingSource.setCacheDurationMinutes(source.getCacheDurationMinutes());
        existingSource.setFallbackData(source.getFallbackData());
        existingSource.setIsActive(source.getIsActive());
        
        return masterDataSourceRepository.save(existingSource);
    }
    
    @Override
    @Transactional
    public void deleteSource(String id) {
        log.info("Deleting master data source: {}", id);
        
        if (!masterDataSourceRepository.existsById(id)) {
            throw new IllegalArgumentException("Master data source not found: " + id);
        }
        
        masterDataSourceRepository.deleteById(id);
    }
    
    @Override
    @CacheEvict(value = "masterData", allEntries = true)
    public void refreshSourceCache(String sourceName) {
        log.info("Refreshing cache for master data source: {}", sourceName);
        // Cache will be cleared, next request will fetch fresh data
    }
    
    @Override
    public boolean existsBySourceName(String sourceName) {
        return masterDataSourceRepository.existsBySourceName(sourceName);
    }
    
    private String buildUrlWithParams(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return baseUrl;
        }
        
        StringBuilder url = new StringBuilder(baseUrl);
        if (!baseUrl.contains("?")) {
            url.append("?");
        } else {
            url.append("&");
        }
        
        params.forEach((key, value) -> {
            url.append(key).append("=").append(value).append("&");
        });
        
        // Remove last &
        if (url.charAt(url.length() - 1) == '&') {
            url.setLength(url.length() - 1);
        }
        
        return url.toString();
    }
    
    private List<Map<String, Object>> parseResponse(String response, String responseMapping) {
        try {
            // Parse response as JSON
            Map<String, Object> responseData = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() { });
            
            // If no mapping config, return as is
            if (responseMapping == null) {
                if (responseData.get("data") instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> data = (List<Map<String, Object>>) responseData.get("data");
                    return data;
                }
                return List.of(responseData);
            }
            
            // Parse mapping config
            Map<String, String> mapping = objectMapper.readValue(responseMapping, new TypeReference<Map<String, String>>() { });
            
            // Extract data using mapping
            String dataPath = mapping.getOrDefault("data_path", "data");
            Object data = responseData.get(dataPath);
            
            if (data instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> items = (List<Map<String, Object>>) data;
                String valueField = mapping.get("value_field");
                String labelField = mapping.get("label_field");
                
                if (valueField != null && labelField != null) {
                    // Transform to standard format
                    return items.stream()
                        .map(item -> {
                            Map<String, Object> transformed = new HashMap<>();
                            transformed.put("value", item.get(valueField));
                            transformed.put("label", item.get(labelField));
                            if (mapping.containsKey("description_field")) {
                                transformed.put("description", item.get(mapping.get("description_field")));
                            }
                            return transformed;
                        })
                        .toList();
                }
                
                return items;
            }
            
            return Collections.emptyList();
            
        } catch (Exception e) {
            log.error("Error parsing response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
    
    @Transactional
    private void updateLastSyncTime(String sourceId) {
        masterDataSourceRepository.findById(sourceId).ifPresent(source -> {
            source.setLastSyncAt(LocalDateTime.now());
            source.setLastError(null); // Clear previous error
            masterDataSourceRepository.save(source);
        });
    }
    
    @Transactional
    private void updateLastError(String sourceId, String error) {
        masterDataSourceRepository.findById(sourceId).ifPresent(source -> {
            source.setLastError(error);
            masterDataSourceRepository.save(source);
        });
    }
}
