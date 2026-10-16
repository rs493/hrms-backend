package com.hrms.backend.onboarding.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.hrms.backend.onboarding.service.OnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.GoogleAppsScriptOnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.LoggingOnboardingMailService;

@Component
public class MailTransportStartupLogger implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(MailTransportStartupLogger.class);

	private final OnboardingMailService onboardingMailService;
	private final OnboardingProperties onboardingProperties;

	public MailTransportStartupLogger(
			OnboardingMailService onboardingMailService,
			OnboardingProperties onboardingProperties) {
		this.onboardingMailService = onboardingMailService;
		this.onboardingProperties = onboardingProperties;
	}

	@Override
	public void run(ApplicationArguments args) {
		String provider = onboardingProperties.getMailProvider();
		boolean relayConfigured = onboardingProperties.getRelay().isConfigured();
		boolean googleActive = onboardingMailService instanceof GoogleAppsScriptOnboardingMailService;
		boolean loggingActive = onboardingMailService instanceof LoggingOnboardingMailService;

		boolean relayUrlConfigured = StringUtils.hasText(onboardingProperties.getRelay().getUrl());
		boolean relaySecretConfigured = StringUtils.hasText(onboardingProperties.getRelay().getSecret());

		log.info(
				"Onboarding mail transport={} provider={} relayUrlConfigured={} relaySecretConfigured={}",
				onboardingMailService.getClass().getSimpleName(),
				provider,
				relayUrlConfigured,
				relaySecretConfigured);

		if (googleActive && relayConfigured) {
			log.info(
					"Google Apps Script onboarding mail is active. "
							+ "Activation emails will be posted to the configured relay URL.");
		}
		if (googleActive && !relayConfigured) {
			log.error(
					"Google Apps Script mail bean is active but relay URL/secret are incomplete. "
							+ "Set app.onboarding.relay.url and app.onboarding.relay.secret "
							+ "(or HRMS_RELAY_URL / HRMS_RELAY_SECRET), e.g. in config/mail-secrets.yml.");
		}
		if (loggingActive) {
			log.warn(
					"Onboarding emails are logged only (mail-provider=logging). "
							+ "Set HRMS_MAIL_PROVIDER=google-apps-script (or remove the override) "
							+ "and configure the relay URL/secret to deliver real email.");
		}
	}
}
