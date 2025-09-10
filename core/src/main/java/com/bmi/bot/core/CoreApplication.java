package com.bmi.bot.core;

import com.bmi.common.config.CommonAutoConfiguration;
import com.bmi.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableCaching
@EnableTransactionManagement
@EnableQuerySpecification(basePackages = {"com.bmi.bot.core"})
@Import(CommonAutoConfiguration.class)
public class CoreApplication {
	public static void main(String[] args) {
		SpringApplication.run(CoreApplication.class, args);
	}
}