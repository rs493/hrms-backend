package com.hrms.backend.identity.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.hrms.backend.identity.repository.JwtTokenRepository;

import jakarta.servlet.http.Cookie;

class JwtAuthenticationFilterTest {

	private final JwtProperties jwtProperties = new JwtProperties();
	private final JwtTokenRepository jwtTokenRepository =
			org.mockito.Mockito.mock(JwtTokenRepository.class);
	private final AuthCookieService authCookieService =
			org.mockito.Mockito.mock(AuthCookieService.class);
	private JwtService jwtService;
	private JwtAuthenticationFilter filter;

	@BeforeEach
	void setUp() {
		jwtProperties.setSecret("0123456789abcdef0123456789abcdef");
		jwtProperties.setExpiration(Duration.ofHours(1));
		jwtService = new JwtService(jwtProperties);
		filter = new JwtAuthenticationFilter(jwtService, jwtTokenRepository, authCookieService);
		SecurityContextHolder.clearContext();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void authenticatesFromAccessTokenCookieWhenTokenExists() throws Exception {
		String token = validToken(7, "admin@hrms.com", List.of("SUPER_ADMIN"), List.of("ROLE_MANAGE"));
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn(token);
		when(jwtTokenRepository.existsByToken(token)).thenReturn(true);

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		assertNotNull(authentication);
		assertEquals("7", authentication.getName());
		assertEquals("admin@hrms.com", authentication.getDetails());
		assertEquals(
				1,
				authentication.getAuthorities().stream()
						.filter(authority -> "PERM_ROLE_MANAGE".equals(authority.getAuthority()))
						.count());
	}

	@Test
	void rejectsValidJwtWhenTokenNotInRepository() throws Exception {
		String token = validToken(7, "admin@hrms.com", List.of("SUPER_ADMIN"), List.of("ROLE_MANAGE"));
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn(token);
		when(jwtTokenRepository.existsByToken(token)).thenReturn(false);

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void ignoresBearerHeaderAndRequiresCookie() throws Exception {
		String token = validToken(7, "admin@hrms.com", List.of("SUPER_ADMIN"), List.of());
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn(null);

		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("Authorization", "Bearer " + token);

		filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void missingCookieLeavesRequestUnauthenticated() throws Exception {
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn(null);

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void invalidTokenIsRejected() throws Exception {
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any()))
				.thenReturn("not-a-valid-jwt");

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void expiredTokenIsRejected() throws Exception {
		Instant past = Instant.now().minus(Duration.ofHours(2));
		String token = jwtService.generateToken(
				7,
				"admin@hrms.com",
				List.of("SUPER_ADMIN"),
				List.of("ROLE_MANAGE"),
				past,
				past.plus(Duration.ofHours(1)));
		when(authCookieService.readAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn(token);

		filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void authCookieServiceReadsNamedCookie() {
		AuthCookieProperties properties = new AuthCookieProperties();
		AuthCookieService realService = new AuthCookieService(properties);
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setCookies(new Cookie(AuthCookieProperties.DEFAULT_COOKIE_NAME, "cookie-jwt"));

		assertEquals("cookie-jwt", realService.readAccessToken(request));
	}

	private String validToken(
			Integer userId,
			String email,
			List<String> roles,
			List<String> permissions) {
		Instant issuedAt = Instant.now();
		return jwtService.generateToken(
				userId,
				email,
				roles,
				permissions,
				issuedAt,
				issuedAt.plus(Duration.ofHours(1)));
	}
}
