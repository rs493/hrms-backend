package com.hrms.backend.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hrms.backend.identity.entity.JwtToken;

import java.time.Instant;

public interface JwtTokenRepository extends JpaRepository<JwtToken, Integer> {

	boolean existsByToken(String token);

	void deleteByToken(String token);

	void deleteByUserId(Integer userId);

	long deleteByExpiresAtLessThanEqual(Instant expiresAt);
}
