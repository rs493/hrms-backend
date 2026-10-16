package com.hrms.backend.onboarding.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hrms.backend.onboarding.entity.UserActivationToken;

public interface UserActivationTokenRepository extends JpaRepository<UserActivationToken, Integer> {

	Optional<UserActivationToken> findByTokenHash(String tokenHash);

	List<UserActivationToken> findByUserUserId(Integer userId);

	boolean existsByUserUserIdAndUsedAtIsNotNull(Integer userId);

	@Query("""
			SELECT DISTINCT t.user.userId
			FROM UserActivationToken t
			WHERE t.user.status = com.hrms.backend.identity.enums.UserStatus.INVITED
			AND NOT EXISTS (
				SELECT 1 FROM UserActivationToken valid
				WHERE valid.user = t.user
				AND valid.usedAt IS NULL
				AND valid.expiresAt > :now
			)
			""")
	List<Integer> findInvitedUserIdsWithNoValidActivationToken(@Param("now") Instant now);
}
