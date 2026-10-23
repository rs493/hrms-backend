package com.hrms.backend.onboarding.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hrms.backend.common.exception.MailDeliveryException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import com.hrms.backend.onboarding.config.GoogleAppsScriptRelayProperties;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

@ExtendWith(OutputCaptureExtension.class)
class GoogleAppsScriptOnboardingMailServiceTest {

	private static final Pattern JSON_STRING = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

	private HttpServer server;
	private String baseUrl;
	private final List<String> receivedBodies = new ArrayList<>();
	private final AtomicInteger postCount = new AtomicInteger();

	@BeforeEach
	void setUp() throws IOException {
		receivedBodies.clear();
		postCount.set(0);
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.setExecutor(Executors.newCachedThreadPool());
		server.start();
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
	}

	@AfterEach
	void tearDown() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void sendSucceedsWhenRelayReturnsOkTrue(CapturedOutput output) {
		server.createContext("/exec", exchange -> {
			if (!"POST".equals(exchange.getRequestMethod())) {
				exchange.sendResponseHeaders(405, -1);
				exchange.close();
				return;
			}
			postCount.incrementAndGet();
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			receivedBodies.add(body);
			writeJson(exchange, 200, "{\"ok\":true,\"message\":\"Email submitted to Google MailApp\"}");
		});

		service("relay-secret").sendOnboardingEmail(
				"new.user@example.com",
				"http://localhost:3000/activate?token=abc123");

		assertEquals(1, postCount.get());
		String payload = receivedBodies.getFirst();
		assertEquals("relay-secret", jsonField(payload, "token"));
		assertEquals("new.user@example.com", jsonField(payload, "to"));
		assertEquals("HRMS account onboarding", jsonField(payload, "subject"));
		assertTrue(jsonField(payload, "textBody").contains("http://localhost:3000/activate?token=abc123"));
		assertFalse(payload.contains("htmlBody"));
		assertTrue(output.getOut().contains("Onboarding email sent via Google Apps Script relay"));
		assertFalse(output.getOut().contains("relay-secret"));
		assertFalse(output.getOut().contains("token=abc123"));
	}

	@Test
	void sendTreatsOkFalseAsFailure(CapturedOutput output) {
		server.createContext("/exec", exchange ->
				writeJson(exchange, 200, "{\"ok\":false,\"error\":\"email_send_failed\"}"));

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("relay-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("email_send_failed"));
		assertTrue(output.toString().contains("email_send_failed"));
		assertFalse(output.toString().contains("relay-secret"));
	}

	@Test
	void sendTreatsUnauthorizedAsFailure(CapturedOutput output) {
		server.createContext("/exec", exchange ->
				writeJson(exchange, 200, "{\"ok\":false,\"error\":\"unauthorized\"}"));

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("wrong-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("unauthorized"));
		assertTrue(output.toString().contains("unauthorized"));
		assertFalse(output.toString().contains("wrong-secret"));
	}

	@Test
	void sendTreatsInvalidJsonAsFailure(CapturedOutput output) {
		server.createContext("/exec", exchange -> writeText(exchange, 200, "not-json"));

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("relay-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("invalid_json"));
		assertTrue(output.toString().contains("invalid_json"));
	}

	@Test
	void sendTreatsHttp4xxAsFailure(CapturedOutput output) {
		server.createContext("/exec", exchange -> writeText(exchange, 400, "bad request"));

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("relay-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("http_400"));
		assertTrue(output.toString().contains("http_400"));
	}

	@Test
	void sendTreatsHttp5xxAsFailure(CapturedOutput output) {
		server.createContext("/exec", exchange -> writeText(exchange, 502, "bad gateway"));

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("relay-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("http_502"));
		assertTrue(output.toString().contains("http_502"));
	}

	@Test
	void sendFollowsTrustedRedirectAndParsesFinalJson(CapturedOutput output) {
		server.createContext("/exec", exchange -> {
			exchange.getResponseHeaders().add("Location", baseUrl + "/final");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		server.createContext("/final", exchange -> {
			assertEquals("GET", exchange.getRequestMethod());
			writeJson(exchange, 200, "{\"ok\":true,\"message\":\"Email submitted to Google MailApp\"}");
		});

		service("relay-secret").sendOnboardingEmail(
				"user@example.com",
				"http://localhost:3000/activate?token=redirect-token");

		assertTrue(output.getOut().contains("Onboarding email sent via Google Apps Script relay"));
		assertFalse(output.toString().contains("redirect-token"));
	}

	@Test
	void sendBlocksDisallowedRedirectHost(CapturedOutput output) {
		server.createContext("/exec", exchange -> {
			exchange.getResponseHeaders().add("Location", "https://evil.example/phish");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});

		MailDeliveryException exception = assertThrows(
				MailDeliveryException.class,
				() -> service("relay-secret")
						.sendOnboardingEmail("user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(exception.getMessage().contains("redirect_missing_or_disallowed")
				|| output.toString().contains("Blocked Google Apps Script redirect"));
	}

	@Test
	void sendThrowsWhenUrlMissing(CapturedOutput output) {
		GoogleAppsScriptRelayProperties properties = new GoogleAppsScriptRelayProperties();
		properties.setSecret("relay-secret");
		GoogleAppsScriptOnboardingMailService mailService =
				new GoogleAppsScriptOnboardingMailService(properties);

		assertThrows(
				MailDeliveryException.class,
				() -> mailService.sendOnboardingEmail(
						"user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(output.toString().contains("HRMS_RELAY_URL")
				|| output.toString().contains("relay send failed"));
		assertFalse(output.toString().contains("relay-secret"));
	}

	@Test
	void sendThrowsWhenSecretMissing(CapturedOutput output) {
		GoogleAppsScriptRelayProperties properties = new GoogleAppsScriptRelayProperties();
		properties.setUrl(baseUrl + "/exec");
		GoogleAppsScriptOnboardingMailService mailService =
				new GoogleAppsScriptOnboardingMailService(properties);

		assertThrows(
				MailDeliveryException.class,
				() -> mailService.sendOnboardingEmail(
						"user@example.com", "http://localhost:3000/activate?token=x"));

		assertTrue(output.toString().contains("HRMS_RELAY_SECRET")
				|| output.toString().contains("relay send failed"));
	}

	@Test
	void requireConfiguredThrowsForBlankSettings() {
		GoogleAppsScriptRelayProperties properties = new GoogleAppsScriptRelayProperties();
		boolean threw = false;
		try {
			properties.requireConfigured();
		} catch (IllegalStateException exception) {
			threw = true;
			assertTrue(exception.getMessage().contains("HRMS_RELAY_URL"));
		}
		assertTrue(threw);
	}

	private GoogleAppsScriptOnboardingMailService service(String secret) {
		GoogleAppsScriptRelayProperties properties = new GoogleAppsScriptRelayProperties();
		properties.setUrl(baseUrl + "/exec");
		properties.setSecret(secret);
		properties.setConnectTimeoutSeconds(2);
		properties.setRequestTimeoutSeconds(5);
		return new GoogleAppsScriptOnboardingMailService(properties);
	}

	private static String jsonField(String json, String field) {
		Matcher matcher = JSON_STRING.matcher(json);
		while (matcher.find()) {
			if (field.equals(matcher.group(1))) {
				return matcher.group(2)
						.replace("\\n", "\n")
						.replace("\\\"", "\"")
						.replace("\\\\", "\\");
			}
		}
		throw new AssertionError("Missing JSON field: " + field);
	}

	private static void writeJson(HttpExchange exchange, int status, String json) throws IOException {
		byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(bytes);
		}
	}

	private static void writeText(HttpExchange exchange, int status, String text) throws IOException {
		byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(bytes);
		}
	}
}
