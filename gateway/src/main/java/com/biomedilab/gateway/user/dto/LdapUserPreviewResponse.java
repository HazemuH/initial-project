package com.biomedilab.gateway.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LdapUserPreviewResponse {
	@JsonProperty("username")
	private String username;

	@JsonProperty("email")
	private String email;

	@JsonProperty("full_name")
	private String fullName;

	@JsonProperty("department")
	private String department;

	@JsonProperty("employee_id")
	private String employeeId;

	@JsonProperty("ldap_dn")
	private String ldapDn;

	@JsonProperty("active")
	private Boolean active;
} 