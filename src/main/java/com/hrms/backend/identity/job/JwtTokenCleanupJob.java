
package com.hrms.backend.identity.job;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.hrms.backend.identity.repository.JwtTokenRepository;

@Component
public class JwtTokenCleanupJob {

    private static final Logger log =
            LoggerFactory.getLogger(JwtTokenCleanupJob.class);

    private final JwtTokenRepository jwtTokenRepository;

    public JwtTokenCleanupJob(
            JwtTokenRepository jwtTokenRepository) {

        this.jwtTokenRepository = jwtTokenRepository;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupExpiredTokens() {

        long deletedCount = jwtTokenRepository
                .deleteByExpiresAtLessThanEqual(Instant.now());

        if (deletedCount > 0) {
            log.info(
                "Deleted {} expired JWT token(s)",
                deletedCount
            );
        }
    }
}
