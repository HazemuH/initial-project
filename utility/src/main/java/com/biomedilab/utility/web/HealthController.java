package com.biomedilab.utility.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/utility/health")
public class HealthController {
	@GetMapping
	public ResponseEntity<String> health() {
		return ResponseEntity.ok("OK");
	}
} 