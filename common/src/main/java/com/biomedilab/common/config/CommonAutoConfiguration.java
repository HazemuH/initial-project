package com.biomedilab.common.config;

import com.biomedilab.common.audit.AuditAspect;
import com.biomedilab.common.storage.ObjectStorageService;
import com.biomedilab.common.storage.impl.S3ObjectStorageService;
import com.biomedilab.common.web.config.ResponseServiceAutoConfiguration;
import com.biomedilab.common.web.config.WebMvcAutoConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({
    WebMvcAutoConfiguration.class,
    ResponseServiceAutoConfiguration.class,
    AuditAspect.class
})
public class CommonAutoConfiguration {

    @Bean
    public ObjectStorageService objectStorageService(
            @Value("${storage.s3.endpoint:}") String endpoint,
            @Value("${storage.s3.region:us-east-1}") String regionId,
            @Value("${storage.s3.force-path-style:true}") boolean forcePath,
            @Value("${storage.s3.access-key:}") String accessKey,
            @Value("${storage.s3.secret-key:}") String secretKey
    ) {
        return new S3ObjectStorageService(endpoint, regionId, forcePath, accessKey, secretKey);
    }
}
