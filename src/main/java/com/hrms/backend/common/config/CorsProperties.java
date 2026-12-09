package com.hrms.backend.common.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "app.security.cors")
public class CorsProperties {

	/**
	 * Comma-separated allowed origins. Override with HRMS_CORS_ALLOWED_ORIGINS.
	 */
	private String allowedOrigins =
			"http://localhost:3000,"
					+ "https://hrms-frontend-nu-one.vercel.app,"
					+ "https://hrms-frontend-git-main-java-c37a.vercel.app,"
					+ "https://hrms-frontend-duiewa4ef-java-c37a.vercel.app"
					+ "https://hrms-frontend-7c1ms5ay9-java-c37a.vercel.app/login";

	public String getAllowedOrigins() {
		return allowedOrigins;
	}

	public void setAllowedOrigins(String allowedOrigins) {
		this.allowedOrigins = allowedOrigins;
	}

	public List<String> resolvedAllowedOrigins() {
		if (!StringUtils.hasText(allowedOrigins)) {
			return List.of();
		}
		return Arrays.stream(allowedOrigins.split(","))
				.map(String::trim)
				.filter(StringUtils::hasText)
				.toList();
	}
}
