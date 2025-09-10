package com.bmi.common.config;

import com.bmi.common.web.config.ResponseServiceAutoConfiguration;
import com.bmi.common.web.config.WebMvcAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({
    WebMvcAutoConfiguration.class,
    ResponseServiceAutoConfiguration.class
})
public class CommonAutoConfiguration {
}
