package com.bmi.bot.utility;

import com.bmi.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableQuerySpecification(basePackages = {
    "com.bmi.bot.utility"
})
public class UtilityApplication {
	public static void main(String[] args) {
		SpringApplication.run(UtilityApplication.class, args);
	}
} 