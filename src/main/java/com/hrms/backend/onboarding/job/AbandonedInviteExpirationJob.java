package com.hrms.backend.onboarding.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hrms.backend.onboarding.service.OnboardingService;

@Component
public class AbandonedInviteExpirationJob {

	private static final Logger log = LoggerFactory.getLogger(AbandonedInviteExpirationJob.class);

	private final OnboardingService onboardingService;

	public AbandonedInviteExpirationJob(OnboardingService onboardingService) {
		this.onboardingService = onboardingService;
	}

	@Scheduled(cron = "0 0 * * * *")
	public void expireAbandonedInvites() {
		try {
			int expiredCount = onboardingService.expireAbandonedInvites();
			if (expiredCount > 0) {
				log.info("Abandoned invite expiration job cancelled {} invite(s)", expiredCount);
			}
		} catch (RuntimeException exception) {
			log.error("Abandoned invite expiration job failed", exception);
		}
	}
}
