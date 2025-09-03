package com.bmi.bot.gateway;

import com.bmi.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@EnableAsync
@EnableScheduling
@EnableQuerySpecification(basePackages = {"com.bmi.bot.gateway"})
public class BotApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(BotApiGatewayApplication.class, args);
    }

}