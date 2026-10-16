package com.hrms.backend.identity.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hrms.backend.identity.dto.AuthenticatedUserResponse;
import com.hrms.backend.identity.dto.AuthenticationResult;
import com.hrms.backend.identity.dto.CsrfTokenResponse;
import com.hrms.backend.identity.dto.LoginRequest;
import com.hrms.backend.identity.dto.LoginResponse;
import com.hrms.backend.identity.security.AuthCookieService;
import com.hrms.backend.identity.service.AuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthenticationService authenticationService;
	private final AuthCookieService authCookieService;

	public AuthController(
			AuthenticationService authenticationService,
			AuthCookieService authCookieService) {
		this.authenticationService = authenticationService;
		this.authCookieService = authCookieService;
	}

	@GetMapping("/csrf")
	public CsrfTokenResponse csrf(CsrfToken csrfToken) {
		return new CsrfTokenResponse(csrfToken.getToken(), csrfToken.getHeaderName());
	}

	@PostMapping("/login")
	public LoginResponse login(
			@Valid @RequestBody LoginRequest request,
			HttpServletResponse response) {
		AuthenticationResult result = authenticationService.login(request);
		authCookieService.writeAccessTokenCookie(
				response,
				result.getAccessToken(),
				result.getExpiresAt());
		return new LoginResponse(result.getExpiresAt());
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		String accessToken = authCookieService.readAccessToken(request);
		authenticationService.logout(accessToken);
		authCookieService.clearAccessTokenCookie(response);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/me")
	public AuthenticatedUserResponse me() {
		return authenticationService.getCurrentUser();
	}
}
