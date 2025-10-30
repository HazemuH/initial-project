package com.biomedilab.utility.web;

import com.biomedilab.utility.dto.EmailMessage;
import com.biomedilab.utility.dto.SmsMessage;
import com.biomedilab.utility.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/utility/notify")
public class NotificationController {
	private final EmailService emailService;

	public NotificationController(EmailService emailService) {
		this.emailService = emailService;
	}

	@PostMapping("/email")
	public ResponseEntity<Void> sendEmail(@RequestBody EmailMessage message) {
		emailService.send(message.to(), message.subject(), message.template(), message.data());
		return ResponseEntity.accepted().build();
	}

	@PostMapping("/sms")
	public ResponseEntity<Void> sendSms(@RequestBody SmsMessage message) {
		return ResponseEntity.accepted().build();
	}
} 