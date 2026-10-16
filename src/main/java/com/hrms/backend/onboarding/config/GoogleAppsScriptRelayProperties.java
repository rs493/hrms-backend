package com.hrms.backend.onboarding.config;

import org.springframework.util.StringUtils;

/**
 * Nested under {@code app.onboarding.relay}. Bound from {@code HRMS_RELAY_URL} /
 * {@code HRMS_RELAY_SECRET}.
 */
public class GoogleAppsScriptRelayProperties {

	private String url = "";

	private String secret = "";

	private int connectTimeoutSeconds = 10;

	private int requestTimeoutSeconds = 30;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

	public int getConnectTimeoutSeconds() {
		return connectTimeoutSeconds;
	}

	public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
		this.connectTimeoutSeconds = connectTimeoutSeconds;
	}

	public int getRequestTimeoutSeconds() {
		return requestTimeoutSeconds;
	}

	public void setRequestTimeoutSeconds(int requestTimeoutSeconds) {
		this.requestTimeoutSeconds = requestTimeoutSeconds;
	}

	public boolean isConfigured() {
		return StringUtils.hasText(url) && StringUtils.hasText(secret);
	}

	public void requireConfigured() {
		if (!StringUtils.hasText(url)) {
			throw new IllegalStateException(
					"Google Apps Script relay URL is not configured. Set HRMS_RELAY_URL.");
		}
		if (!StringUtils.hasText(secret)) {
			throw new IllegalStateException(
					"Google Apps Script relay secret is not configured. Set HRMS_RELAY_SECRET.");
		}
	}
}
