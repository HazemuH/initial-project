package com.bmi.bot.gateway;

import com.bmi.common.config.CommonAutoConfiguration;
import com.bmi.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableQuerySpecification(basePackages = {"com.bmi.bot.gateway"})
@Import(CommonAutoConfiguration.class)
public class BotApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(BotApiGatewayApplication.class, args);
    }

}