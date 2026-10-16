package com.hrms.backend.onboarding.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import com.hrms.backend.onboarding.service.OnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.GoogleAppsScriptOnboardingMailService;
import com.hrms.backend.onboarding.serviceImpl.LoggingOnboardingMailService;

class OnboardingMailConfigurationTest {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(OnboardingMailConfiguration.class, TestBeans.class);

	@Test
	void googleAppsScriptProviderRegistersExactlyOneMailServiceWhenRelayConfigured() {
		contextRunner
				.withPropertyValues(
						"app.onboarding.mail-provider=google-apps-script",
						"app.onboarding.relay.url=https://script.google.com/macros/s/example/exec",
						"app.onboarding.relay.secret=test-secret")
				.run(context -> {
					assertThat(context).hasSingleBean(OnboardingMailService.class);
					assertThat(context.getBean(OnboardingMailService.class))
							.isInstanceOf(GoogleAppsScriptOnboardingMailService.class);
					assertThat(context).doesNotHaveBean(LoggingOnboardingMailService.class);
				});
	}

	@Test
	void googleAppsScriptProviderFailsWhenRelayMissing() {
		contextRunner
				.withPropertyValues("app.onboarding.mail-provider=google-apps-script")
				.run(context -> assertThat(context).hasFailed());
	}

	@Test
	void loggingProviderRegistersLoggingServiceOnly() {
		contextRunner
				.withPropertyValues("app.onboarding.mail-provider=logging")
				.run(context -> {
					assertThat(context).hasSingleBean(OnboardingMailService.class);
					assertThat(context.getBean(OnboardingMailService.class))
							.isInstanceOf(LoggingOnboardingMailService.class);
				});
	}

	@Test
	void relayRequireConfiguredSurfacesClearErrors() {
		GoogleAppsScriptRelayProperties properties = new GoogleAppsScriptRelayProperties();
		assertThatThrownBy(properties::requireConfigured)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("HRMS_RELAY_URL");
		properties.setUrl("https://script.google.com/macros/s/example/exec");
		assertThatThrownBy(properties::requireConfigured)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("HRMS_RELAY_SECRET");
	}

	@Configuration
	@EnableConfigurationProperties(OnboardingProperties.class)
	static class TestBeans {
	}
}
