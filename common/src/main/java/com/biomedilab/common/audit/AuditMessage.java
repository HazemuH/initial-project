package com.biomedilab.common.audit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditMessage {
	private String id;
	private String occurredAt; // ISO-8601
	private String username;
	private String action;
	private String resource;
	private String correlationId;
	private String httpMethod;
	private String path;
	private String clientIp;
	private String device;
	private String beforeJson;
	private String afterJson;
	private String eventType; // CHANGES, USER_LOGIN, SYSTEM, USER_ACCESS
	private String role;      // SUPERADMIN, USER
	private String module;    // e.g., USER_MANAGEMENT, RBAC, etc.
	private String actionDetails;
	private String status; // SUCCESS or ERROR
	private String errorMessage;
	private Long durationMs;
} 