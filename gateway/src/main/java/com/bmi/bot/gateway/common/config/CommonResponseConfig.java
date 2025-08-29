package com.bmi.bot.gateway.common.config;

import com.bmi.common.web.service.ResponseService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonResponseConfig {

	@Bean
	public ResponseService responseService() {
		return new ResponseService();
	}
} 