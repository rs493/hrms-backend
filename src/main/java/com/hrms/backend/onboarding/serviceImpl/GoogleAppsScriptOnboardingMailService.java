package com.hrms.backend.onboarding.serviceImpl;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import com.hrms.backend.common.exception.MailDeliveryException;
import com.hrms.backend.onboarding.config.GoogleAppsScriptRelayProperties;
import com.hrms.backend.onboarding.service.OnboardingMailService;

public class GoogleAppsScriptOnboardingMailService implements OnboardingMailService {

	private static final Logger log = LoggerFactory.getLogger(GoogleAppsScriptOnboardingMailService.class);

	private static final String SUBJECT = "HRMS account onboarding";

	private static final int MAX_REDIRECTS = 5;

	private static final Set<String> ALLOWED_REDIRECT_HOSTS = Set.of(
			"script.google.com",
			"script.googleusercontent.com");

	private static final Pattern OK_PATTERN = Pattern.compile("\"ok\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);

	private static final Pattern ERROR_PATTERN = Pattern.compile("\"error\"\\s*:\\s*\"([^\"]*)\"");

	private static final Pattern MESSAGE_PATTERN = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"");

	private final GoogleAppsScriptRelayProperties relayProperties;
	private final HttpClient httpClient;

	public GoogleAppsScriptOnboardingMailService(GoogleAppsScriptRelayProperties relayProperties) {
		this(relayProperties, buildClient(relayProperties));
	}

	GoogleAppsScriptOnboardingMailService(
			GoogleAppsScriptRelayProperties relayProperties,
			HttpClient httpClient) {
		this.relayProperties = relayProperties;
		this.httpClient = httpClient;
	}

	private static HttpClient buildClient(GoogleAppsScriptRelayProperties relayProperties) {
		return HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(Math.max(1, relayProperties.getConnectTimeoutSeconds())))
				.followRedirects(HttpClient.Redirect.NEVER)
				.build();
	}

	@Override
	public void sendOnboardingEmail(String email, String activationLink) {
		try {
			relayProperties.requireConfigured();
			String textBody = buildTextBody(activationLink);
			String jsonBody = buildRelayJson(email, textBody);
			RelayOutcome outcome = postWithTrustedRedirects(URI.create(relayProperties.getUrl().trim()), jsonBody);
			if (!outcome.ok()) {
				log.error(
						"Google Apps Script relay rejected onboarding email for {}. error={}",
						email,
						outcome.error());
				throw new MailDeliveryException(
						"Onboarding email relay rejected the message: " + outcome.error());
			}
			log.info("Onboarding email sent via Google Apps Script relay to {}", email);
		} catch (MailDeliveryException exception) {
			throw exception;
		} catch (RuntimeException | IOException | InterruptedException exception) {
			if (exception instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			log.error(
					"Google Apps Script relay send failed for {}. cause={}. "
							+ "Check relay URL reachability, Apps Script deployment, and that the secret matches "
							+ "Script Properties HRMS_RELAY_SECRET. Response ok:true is required for delivery.",
					email,
					exception.getClass().getSimpleName(),
					exception);
			throw new MailDeliveryException(
					"Onboarding email relay failed: " + exception.getClass().getSimpleName(),
					exception);
		}
	}

	private String buildRelayJson(String email, String textBody) {
		return """
				{"token":%s,"to":%s,"subject":%s,"textBody":%s}
				""".formatted(
				jsonString(relayProperties.getSecret()),
				jsonString(email),
				jsonString(SUBJECT),
				jsonString(textBody)).trim();
	}

	private static String jsonString(String value) {
		String safe = value == null ? "" : value;
		StringBuilder builder = new StringBuilder(safe.length() + 16);
		builder.append('"');
		for (int i = 0; i < safe.length(); i++) {
			char ch = safe.charAt(i);
			switch (ch) {
				case '\\' -> builder.append("\\\\");
				case '"' -> builder.append("\\\"");
				case '\b' -> builder.append("\\b");
				case '\f' -> builder.append("\\f");
				case '\n' -> builder.append("\\n");
				case '\r' -> builder.append("\\r");
				case '\t' -> builder.append("\\t");
				default -> {
					if (ch < 0x20) {
						builder.append(String.format(Locale.ROOT, "\\u%04x", (int) ch));
					} else {
						builder.append(ch);
					}
				}
			}
		}
		builder.append('"');
		return builder.toString();
	}

	private static String buildTextBody(String activationLink) {
		return """
				Welcome to HRMS.

				Your HRMS account has been created.

				Please click the link below to create your password and activate your account:

				%s

				This activation link will expire after the configured period.
				""".formatted(activationLink);
	}

	private RelayOutcome postWithTrustedRedirects(URI initialUri, String jsonBody)
			throws IOException, InterruptedException {
		URI currentUri = initialUri;
		boolean usePost = true;
		Duration timeout = Duration.ofSeconds(Math.max(1, relayProperties.getRequestTimeoutSeconds()));

		for (int attempt = 0; attempt <= MAX_REDIRECTS; attempt++) {
			HttpRequest.Builder builder = HttpRequest.newBuilder(currentUri).timeout(timeout);
			HttpRequest request = usePost
					? builder.header("Content-Type", "application/json")
							.POST(HttpRequest.BodyPublishers.ofString(jsonBody))
							.build()
					: builder.GET().build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			int status = response.statusCode();

			if (isRedirect(status)) {
				URI next = resolveRedirect(
						initialUri,
						currentUri,
						response.headers().firstValue("Location").orElse(null));
				if (next == null) {
					return RelayOutcome.failure("redirect_missing_or_disallowed");
				}
				currentUri = next;
				usePost = status == 307 || status == 308;
				continue;
			}

			if (status < 200 || status >= 300) {
				return RelayOutcome.failure("http_" + status);
			}

			return parseRelayBody(response.body());
		}

		return RelayOutcome.failure("too_many_redirects");
	}

	private RelayOutcome parseRelayBody(String body) {
		if (!StringUtils.hasText(body)) {
			return RelayOutcome.failure("empty_response");
		}
		Matcher okMatcher = OK_PATTERN.matcher(body);
		if (!okMatcher.find()) {
			return RelayOutcome.failure("invalid_json");
		}
		boolean ok = Boolean.parseBoolean(okMatcher.group(1));
		if (ok) {
			return RelayOutcome.success();
		}
		Matcher errorMatcher = ERROR_PATTERN.matcher(body);
		if (errorMatcher.find() && StringUtils.hasText(errorMatcher.group(1))) {
			return RelayOutcome.failure(errorMatcher.group(1));
		}
		Matcher messageMatcher = MESSAGE_PATTERN.matcher(body);
		if (messageMatcher.find() && StringUtils.hasText(messageMatcher.group(1))) {
			return RelayOutcome.failure(messageMatcher.group(1));
		}
		return RelayOutcome.failure("ok_false");
	}

	private static boolean isRedirect(int status) {
		return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
	}

	private static URI resolveRedirect(URI initialUri, URI currentUri, String location) {
		if (!StringUtils.hasText(location)) {
			return null;
		}
		URI redirectUri = currentUri.resolve(location.trim());
		if (!isAllowedRedirect(initialUri, redirectUri)) {
			log.warn("Blocked Google Apps Script redirect to disallowed host");
			return null;
		}
		String scheme = redirectUri.getScheme();
		if (scheme == null) {
			return null;
		}
		boolean https = scheme.equalsIgnoreCase("https");
		boolean loopbackHttp = scheme.equalsIgnoreCase("http") && isLoopbackHost(redirectUri.getHost());
		if (!https && !loopbackHttp) {
			log.warn("Blocked Google Apps Script redirect with non-HTTPS scheme");
			return null;
		}
		return redirectUri;
	}

	private static boolean isAllowedRedirect(URI initialUri, URI redirectUri) {
		String host = redirectUri.getHost();
		if (!StringUtils.hasText(host)) {
			return false;
		}
		String normalized = host.toLowerCase(Locale.ROOT);
		if (ALLOWED_REDIRECT_HOSTS.contains(normalized)
				|| normalized.endsWith(".script.googleusercontent.com")) {
			return true;
		}
		String initialHost = initialUri.getHost();
		return StringUtils.hasText(initialHost) && initialHost.equalsIgnoreCase(host);
	}

	private static boolean isLoopbackHost(String host) {
		if (!StringUtils.hasText(host)) {
			return false;
		}
		String normalized = host.toLowerCase(Locale.ROOT);
		return normalized.equals("localhost")
				|| normalized.equals("127.0.0.1")
				|| normalized.equals("[::1]");
	}

	private record RelayOutcome(boolean ok, String error) {

		static RelayOutcome success() {
			return new RelayOutcome(true, null);
		}

		static RelayOutcome failure(String error) {
			return new RelayOutcome(false, error);
		}
	}
}
