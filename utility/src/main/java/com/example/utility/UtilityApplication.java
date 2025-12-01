package com.example.utility;

import com.example.common.specification.annotation.EnableQuerySpecification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableQuerySpecification(basePackages = {
    "com.example.utility"
})
public class UtilityApplication {
	public static void main(String[] args) {
		SpringApplication.run(UtilityApplication.class, args);
	}
} 