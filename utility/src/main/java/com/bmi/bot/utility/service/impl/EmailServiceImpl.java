package com.bmi.bot.utility.service.impl;

import com.bmi.bot.utility.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Email Service Implementation
 * Logs email intents in dev; integrate provider in production via config
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Override
    public void send(String to, String subject, String template, Map<String, Object> data) {
        log.info("Sending email to: {}, subject: {}, template: {}, data: {}", to, subject, template, data);
        // Integrate a provider (SMTP/API) via configuration in production environments.
    }
} 