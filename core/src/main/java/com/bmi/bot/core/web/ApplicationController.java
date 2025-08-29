package com.bmi.bot.core.web;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Validated
@RestController
@RequestMapping(path = "/core")
public class ApplicationController {
	@PostMapping("/pl/applications")
	public ResponseEntity<Map<String, Object>> createPersonalLoan(@RequestBody Map<String, Object> request) {
		return ResponseEntity.ok(Map.of("status", "accepted"));
	}

	@PostMapping("/cc/applications")
	public ResponseEntity<Map<String, Object>> createCreditCard(@RequestBody Map<String, Object> request) {
		return ResponseEntity.ok(Map.of("status", "accepted"));
	}

	@PostMapping("/whistleblowing/reports")
	public ResponseEntity<Map<String, Object>> createWhistleblowing(@RequestBody Map<String, Object> request) {
		return ResponseEntity.ok(Map.of("status", "accepted"));
	}

	@GetMapping("/applications/{id}")
	public ResponseEntity<Map<String, Object>> getStatus(@PathVariable @NotBlank String id) {
		return ResponseEntity.ok(Map.of("id", id, "status", "processing"));
	}
} 