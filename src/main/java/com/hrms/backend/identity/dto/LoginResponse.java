package com.hrms.backend.identity.dto;

import java.time.Instant;

/**
 * Public login response. Does not include the JWT (delivered via HttpOnly cookie).
 */
public class LoginResponse {

	private Instant expiresAt;

	public LoginResponse() {
	}

	public LoginResponse(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}
}
