package com.hrms.backend.onboarding.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@ConfigurationProperties(prefix = "app.onboarding")
public class OnboardingProperties {

	private String activationBaseUrl = "http://localhost:3000/activate";

	private int activationTokenExpirationMinutes = 60;

	/**
	 * Active onboarding mail provider: {@code google-apps-script} or {@code logging}.
	 * Bound from {@code HRMS_MAIL_PROVIDER}.
	 */
	private String mailProvider = "google-apps-script";

	@NestedConfigurationProperty
	private final GoogleAppsScriptRelayProperties relay = new GoogleAppsScriptRelayProperties();

	public String getActivationBaseUrl() {
		return activationBaseUrl;
	}

	public void setActivationBaseUrl(String activationBaseUrl) {
		this.activationBaseUrl = activationBaseUrl;
	}

	public int getActivationTokenExpirationMinutes() {
		return activationTokenExpirationMinutes;
	}

	public void setActivationTokenExpirationMinutes(int activationTokenExpirationMinutes) {
		this.activationTokenExpirationMinutes = activationTokenExpirationMinutes;
	}

	public String getMailProvider() {
		return mailProvider;
	}

	public void setMailProvider(String mailProvider) {
		this.mailProvider = mailProvider;
	}

	public GoogleAppsScriptRelayProperties getRelay() {
		return relay;
	}
}
