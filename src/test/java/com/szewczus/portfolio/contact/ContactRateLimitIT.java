package com.szewczus.portfolio.contact;

import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// Uses a real server, because Tomcat is what reads the client address from X-Forwarded-For
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "contact.rate-limit.max-messages=2")
@ActiveProfiles("test")
class ContactRateLimitIT {

    @Value("${local.server.port}")
    private int port;

    @MockitoBean
    private SubmitContactMessageUseCase submitContactMessage;

    @Test
    void limitsMessagesPerClientBehindProxy() throws Exception {
        when(submitContactMessage.submit(any())).thenReturn(
                new ContactMessage("Anna", "Nowak", "anna@example.com", "Hello", Instant.parse("2026-01-01T12:00:00Z")));

        assertThat(sendFrom("203.0.113.1")).isEqualTo(201);
        assertThat(sendFrom("203.0.113.1")).isEqualTo(201);
        assertThat(sendFrom("203.0.113.1")).isEqualTo(429);
        // The proxy adds the real address at the end, so one made up by the client must not help
        assertThat(sendFrom("198.51.100.9, 203.0.113.1")).isEqualTo(429);
        assertThat(sendFrom("203.0.113.2")).isEqualTo(201);
    }

    private int sendFrom(String forwardedFor) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:%d/api/contact".formatted(port)))
                .header("Content-Type", "application/json")
                .header("X-Forwarded-For", forwardedFor)
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello"}
                        """))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }
}
