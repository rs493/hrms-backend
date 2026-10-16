package com.hrms.backend.identity.security;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthCookieService {

	private final AuthCookieProperties properties;

	public AuthCookieService(AuthCookieProperties properties) {
		this.properties = properties;
	}

	public String cookieName() {
		return properties.getName();
	}

	public void writeAccessTokenCookie(
			HttpServletResponse response,
			String accessToken,
			Instant expiresAt) {
		Duration maxAge = Duration.between(Instant.now(), expiresAt);
		if (maxAge.isNegative() || maxAge.isZero()) {
			maxAge = Duration.ofSeconds(1);
		}
		response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(accessToken, maxAge).toString());
	}

	public void clearAccessTokenCookie(HttpServletResponse response) {
		response.addHeader(HttpHeaders.SET_COOKIE, buildCookie("", Duration.ZERO).toString());
	}

	public String readAccessToken(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		String cookieName = properties.getName();
		for (Cookie cookie : cookies) {
			if (cookieName.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
				return cookie.getValue().trim();
			}
		}
		return null;
	}

	private ResponseCookie buildCookie(String value, Duration maxAge) {
		return ResponseCookie.from(properties.getName(), value == null ? "" : value)
				.httpOnly(true)
				.secure(properties.isSecure())
				.path("/")
				.maxAge(maxAge)
				.sameSite(properties.getSameSite())
				.build();
	}
}
