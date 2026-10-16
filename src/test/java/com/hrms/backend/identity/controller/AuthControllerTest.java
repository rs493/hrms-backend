package com.hrms.backend.identity.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import com.hrms.backend.identity.dto.AuthenticatedUserResponse;
import com.hrms.backend.identity.dto.AuthenticationResult;
import com.hrms.backend.identity.dto.CsrfTokenResponse;
import com.hrms.backend.identity.dto.LoginRequest;
import com.hrms.backend.identity.dto.LoginResponse;
import com.hrms.backend.identity.security.AuthCookieService;
import com.hrms.backend.identity.service.AuthenticationService;

class AuthControllerTest {

	private final AuthenticationService authenticationService =
			org.mockito.Mockito.mock(AuthenticationService.class);
	private final AuthCookieService authCookieService =
			org.mockito.Mockito.mock(AuthCookieService.class);
	private final AuthController controller =
			new AuthController(authenticationService, authCookieService);

	@Test
	void loginSetsHttpOnlyCookieAndOmitsJwtFromBody() {
		Instant expiresAt = Instant.parse("2026-09-28T13:00:00Z");
		when(authenticationService.login(any(LoginRequest.class)))
				.thenReturn(new AuthenticationResult("jwt-value", expiresAt));
		MockHttpServletResponse response = new MockHttpServletResponse();

		LoginResponse body = controller.login(
				new LoginRequest("admin@hrms.com", "password"),
				response);

		assertEquals(expiresAt, body.getExpiresAt());
		verify(authCookieService).writeAccessTokenCookie(eq(response), eq("jwt-value"), eq(expiresAt));
	}

	@Test
	void logoutRevokesCookieTokenAndClearsCookie() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		when(authCookieService.readAccessToken(request)).thenReturn("jwt-value");

		ResponseEntity<Void> result = controller.logout(request, response);

		assertEquals(204, result.getStatusCode().value());
		verify(authenticationService).logout("jwt-value");
		verify(authCookieService).clearAccessTokenCookie(response);
	}

	@Test
	void logoutClearsCookieWhenTokenMissing() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		when(authCookieService.readAccessToken(request)).thenReturn(null);

		ResponseEntity<Void> result = controller.logout(request, response);

		assertEquals(204, result.getStatusCode().value());
		verify(authenticationService).logout(null);
		verify(authCookieService).clearAccessTokenCookie(response);
	}

	@Test
	void csrfReturnsTokenPayload() {
		CsrfToken csrfToken = new DefaultCsrfToken("X-XSRF-TOKEN", "_csrf", "csrf-value");

		CsrfTokenResponse body = controller.csrf(csrfToken);

		assertEquals("csrf-value", body.getToken());
		assertEquals("X-XSRF-TOKEN", body.getHeaderName());
	}

	@Test
	void meReturnsCurrentUser() {
		AuthenticatedUserResponse user = new AuthenticatedUserResponse(
				7,
				"admin@hrms.com",
				List.of("SUPER_ADMIN"),
				List.of("ROLE_MANAGE"),
				null);
		when(authenticationService.getCurrentUser()).thenReturn(user);

		AuthenticatedUserResponse result = controller.me();

		assertNotNull(result);
		assertEquals(7, result.getUserId());
		assertNull(result.getExpiresAt());
		verify(authenticationService).getCurrentUser();
	}
}
