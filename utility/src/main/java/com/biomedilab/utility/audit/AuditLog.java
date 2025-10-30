package com.biomedilab.utility.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {
	public enum Status { SUCCESS, ERROR }

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private String id = UUID.randomUUID().toString();

	@Column(name = "occurred_at", nullable = false)
	private OffsetDateTime occurredAt = OffsetDateTime.now();

	@Column(name = "username")
	private String username;

	@Column(name = "action")
	private String action;

	@Column(name = "resource")
	private String resource;

	@Column(name = "correlation_id")
	private String correlationId;

	@Column(name = "http_method")
	private String httpMethod;

	@Column(name = "path")
	private String path;

	@Column(name = "client_ip")
	private String clientIp;

	@Column(name = "device")
	private String device;

	@Column(name = "before_json", columnDefinition = "TEXT")
	private String beforeJson;

	@Column(name = "after_json", columnDefinition = "TEXT")
	private String afterJson;

	@Column(name = "event_type")
	private String eventType; // CHANGES, USER_LOGIN, SYSTEM, USER_ACCESS

	@Column(name = "role")
	private String role;

	@Column(name = "module")
	private String module;

	@Column(name = "action_details", columnDefinition = "TEXT")
	private String actionDetails;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private Status status = Status.SUCCESS;

	@Column(name = "error_message")
	private String errorMessage;

	@Column(name = "duration_ms")
	private Long durationMs;
} 