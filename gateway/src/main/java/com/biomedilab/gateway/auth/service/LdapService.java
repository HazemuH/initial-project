package com.biomedilab.gateway.auth.service;

/**
 * LDAP Service Interface
 * Handles LDAP authentication for regular users
 */
public interface LdapService {

	/**
	 * Authenticate user against LDAP
	 * 
	 * @param username username to authenticate
	 * @param password password to validate
	 * @param clientIp client IP address for audit logging
	 * @return LDAP authentication result
	 */
	LdapAuthenticationResult authenticateUser(String username, String password, String clientIp);

	/**
	 * Check if user exists in LDAP
	 * 
	 * @param username username to check
	 * @return true if user exists in LDAP
	 */
	boolean userExists(String username);

	/**
	 * Get user details from LDAP
	 * 
	 * @param username username to get details for
	 * @return user details from LDAP
	 */
	LdapUserDetails getUserDetails(String username);

	/**
	 * Test LDAP connection
	 * 
	 * @return true if LDAP connection is successful
	 */
	boolean testConnection();

	/**
	 * Search for user by username in LDAP
	 * 
	 * @param username username to search for
	 * @return Optional containing user details if found
	 */
	java.util.Optional<LdapUserDetails> searchUserByUsername(String username);

	/**
	 * LDAP Authentication Result
	 */
	class LdapAuthenticationResult {
		private final boolean authenticated;
		private final String message;
		private final LdapUserDetails userDetails;
		private final String errorCode;

		public LdapAuthenticationResult(boolean success, String message, LdapUserDetails userDetails, String errorCode) {
			this.authenticated = success;
			this.message = message;
			this.userDetails = userDetails;
			this.errorCode = errorCode;
		}

		public static LdapAuthenticationResult success(LdapUserDetails userDetails) {
			return new LdapAuthenticationResult(true, "Authentication successful", userDetails, null);
		}

		public static LdapAuthenticationResult failure(String message, String errorCode) {
			return new LdapAuthenticationResult(false, message, null, errorCode);
		}

		public boolean isSuccess() {
			return authenticated;
		}

		public String getMessage() {
			return message;
		}

		public LdapUserDetails getUserDetails() {
			return userDetails;
		}

		public String getErrorCode() {
			return errorCode;
		}
	}

	/**
	 * LDAP User Details
	 */
	class LdapUserDetails {
		private final String username;
		private final String displayName;
		private final String email;
		private final String department;
		private final String employeeId;
		private final boolean active;
		private final String distinguishedName;

		public LdapUserDetails(String username, String displayName, String email, String department, 
		                     String employeeId, boolean isActive, String distinguishedName) {
			this.username = username;
			this.displayName = displayName;
			this.email = email;
			this.department = department;
			this.employeeId = employeeId;
			this.active = isActive;
			this.distinguishedName = distinguishedName;
		}

		public String getUsername() {
			return username;
		}

		public String getDisplayName() {
			return displayName;
		}

		public String getEmail() {
			return email;
		}

		public String getDepartment() {
			return department;
		}

		public String getEmployeeId() {
			return employeeId;
		}

		public boolean isActive() {
			return active;
		}

		public String getDistinguishedName() {
			return distinguishedName;
		}
	}
} 