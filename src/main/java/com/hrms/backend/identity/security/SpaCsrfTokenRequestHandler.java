package com.hrms.backend.identity.security;

import java.util.function.Supplier;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cross-origin SPA CSRF handler.
 * <p>
 * Uses the raw token (no XOR) so {@code GET /api/v1/auth/csrf} JSON matches the
 * {@code XSRF-TOKEN} cookie value the browser sends back on state-changing requests.
 * XOR encoding breaks that flow because each {@code getToken()} can produce a new value.
 */
public final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

	private final CsrfTokenRequestAttributeHandler delegate = new CsrfTokenRequestAttributeHandler();

	public SpaCsrfTokenRequestHandler() {
		// Render the token as a request attribute so CookieCsrfTokenRepository persists it.
		this.delegate.setCsrfRequestAttributeName("_csrf");
	}

	@Override
	public void handle(
			HttpServletRequest request,
			HttpServletResponse response,
			Supplier<CsrfToken> csrfToken) {
		this.delegate.handle(request, response, csrfToken);
		// Force token load/save so Set-Cookie is written on GET /auth/csrf.
		csrfToken.get();
	}

	@Override
	public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
		return this.delegate.resolveCsrfTokenValue(request, csrfToken);
	}
}
