package com.bmi.common.config;

import com.bmi.common.audit.AuditAspect;
import com.bmi.common.web.config.ResponseServiceAutoConfiguration;
import com.bmi.common.web.config.WebMvcAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({
    WebMvcAutoConfiguration.class,
    ResponseServiceAutoConfiguration.class,
    AuditAspect.class
})
public class CommonAutoConfiguration {
}
