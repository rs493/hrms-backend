package com.hrms.backend.identity.dto;

import java.time.Instant;

/**
 * Internal login result. Carries the JWT for cookie creation; must not be serialized to clients.
 */
public final class AuthenticationResult {

	private final String accessToken;

	private final Instant expiresAt;

	public AuthenticationResult(String accessToken, Instant expiresAt) {
		this.accessToken = accessToken;
		this.expiresAt = expiresAt;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}
}
