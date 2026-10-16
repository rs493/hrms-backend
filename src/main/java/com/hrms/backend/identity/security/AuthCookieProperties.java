package com.hrms.backend.identity.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.auth-cookie")
public class AuthCookieProperties {

	public static final String DEFAULT_COOKIE_NAME = "HRMS_ACCESS_TOKEN";

	private String name = DEFAULT_COOKIE_NAME;

	/**
	 * When true, cookie requires HTTPS (required with SameSite=None).
	 */
	private boolean secure = false;

	/**
	 * SameSite attribute: Lax for local same-site; None for cross-site (Vercel/Render).
	 */
	private String sameSite = "Lax";

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isSecure() {
		return secure;
	}

	public void setSecure(boolean secure) {
		this.secure = secure;
	}

	public String getSameSite() {
		return sameSite;
	}

	public void setSameSite(String sameSite) {
		this.sameSite = sameSite;
	}
}
