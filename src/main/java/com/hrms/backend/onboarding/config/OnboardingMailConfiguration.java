package com.hrms.backend.onboarding.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.hrms.backend.onboarding.service.OnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.GoogleAppsScriptOnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.LoggingOnboardingMailService;

@Configuration
public class OnboardingMailConfiguration {

	private static final Logger log = LoggerFactory.getLogger(OnboardingMailConfiguration.class);

	@Bean
	@Primary
	@ConditionalOnProperty(
			prefix = "app.onboarding",
			name = "mail-provider",
			havingValue = "google-apps-script",
			matchIfMissing = true)
	OnboardingMailService googleAppsScriptOnboardingMailService(OnboardingProperties onboardingProperties) {
		GoogleAppsScriptRelayProperties relay = onboardingProperties.getRelay();
		relay.requireConfigured();
		log.info("Registering Google Apps Script onboarding mail service");
		return new GoogleAppsScriptOnboardingMailService(relay);
	}

	@Bean
	@ConditionalOnProperty(prefix = "app.onboarding", name = "mail-provider", havingValue = "logging")
	@ConditionalOnMissingBean(OnboardingMailService.class)
	OnboardingMailService loggingOnboardingMailService() {
		log.warn("Registering logging onboarding mail service — emails are not delivered.");
		return new LoggingOnboardingMailService();
	}
}
