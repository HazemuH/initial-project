package com.biomedilab.core.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"default","dev"})
public class LoggingConfig {
    // Reserved for future structured logging beans if needed
}


