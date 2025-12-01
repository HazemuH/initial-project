package com.example.utility.service;

import java.util.Map;

public interface EmailService {
	void send(String to, String subject, String template, Map<String, Object> data);
} 