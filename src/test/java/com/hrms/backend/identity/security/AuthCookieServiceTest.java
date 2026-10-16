package com.hrms.backend.identity.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;

class AuthCookieServiceTest {

	@Test
	void writeAccessTokenCookieIsHttpOnlyWithConfiguredAttributes() {
		AuthCookieProperties properties = new AuthCookieProperties();
		properties.setSecure(true);
		properties.setSameSite("None");
		AuthCookieService service = new AuthCookieService(properties);
		MockHttpServletResponse response = new MockHttpServletResponse();

		service.writeAccessTokenCookie(
				response,
				"jwt-value",
				Instant.now().plusSeconds(3600));

		String setCookie = response.getHeader(HttpHeaders.SET_COOKIE);
		assertTrue(setCookie.contains("HRMS_ACCESS_TOKEN=jwt-value"));
		assertTrue(setCookie.toLowerCase().contains("httponly"));
		assertTrue(setCookie.toLowerCase().contains("secure"));
		assertTrue(setCookie.contains("SameSite=None"));
		assertTrue(setCookie.contains("Path=/"));
	}

	@Test
	void clearAccessTokenCookieExpiresImmediately() {
		AuthCookieService service = new AuthCookieService(new AuthCookieProperties());
		MockHttpServletResponse response = new MockHttpServletResponse();

		service.clearAccessTokenCookie(response);

		String setCookie = response.getHeader(HttpHeaders.SET_COOKIE);
		assertTrue(setCookie.contains("HRMS_ACCESS_TOKEN="));
		assertTrue(setCookie.contains("Max-Age=0") || setCookie.contains("Max-Age=0;"));
		assertEquals(true, setCookie.toLowerCase().contains("httponly"));
	}
}
