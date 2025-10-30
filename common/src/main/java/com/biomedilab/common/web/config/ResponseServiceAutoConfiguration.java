package com.biomedilab.common.web.config;

import com.biomedilab.common.web.service.ResponseService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for ResponseService
 * Provides standardized API response handling
 */
@Configuration
public class ResponseServiceAutoConfiguration {

    /**
     * ResponseService bean for standardized API responses
     * Only created if no other ResponseService bean exists
     */
    @Bean
    @ConditionalOnMissingBean
    public ResponseService responseService() {
        return new ResponseService();
    }
}
