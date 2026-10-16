package com.hrms.backend.identity.dto;

import java.time.Instant;
import java.util.List;

public class AuthenticatedUserResponse {

	private Integer userId;

	private String email;

	private List<String> roles;

	private List<String> permissions;

	private Instant expiresAt;

	public AuthenticatedUserResponse() {
	}

	public AuthenticatedUserResponse(
			Integer userId,
			String email,
			List<String> roles,
			List<String> permissions,
			Instant expiresAt) {
		this.userId = userId;
		this.email = email;
		this.roles = roles;
		this.permissions = permissions;
		this.expiresAt = expiresAt;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public List<String> getPermissions() {
		return permissions;
	}

	public void setPermissions(List<String> permissions) {
		this.permissions = permissions;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}
}
