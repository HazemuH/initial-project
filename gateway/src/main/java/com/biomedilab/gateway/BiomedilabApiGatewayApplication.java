package com.biomedilab.gateway;

import com.biomedilab.common.config.CommonAutoConfiguration;
import com.biomedilab.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableQuerySpecification(basePackages = {"com.biomedilab.gateway"})
@Import(CommonAutoConfiguration.class)
public class BiomedilabApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(BiomedilabApiGatewayApplication.class, args);
    }

}